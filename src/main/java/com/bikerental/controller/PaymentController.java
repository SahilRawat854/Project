package com.bikerental.controller;

import com.bikerental.model.Payment;
import com.bikerental.security.CustomUserDetailsService.UserPrincipal;
import com.bikerental.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.Webhook;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST controller for payment operations.
 * Handles Stripe payment intents and webhooks.
 */
@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentController {
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @Value("${app.payment.stripe.webhook-secret}")
    private String webhookSecret;

    /**
     * Create payment intent for booking
     */
    @PostMapping("/create-intent")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createPaymentIntent(@Valid @RequestBody CreatePaymentIntentRequest request,
                                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            PaymentIntent paymentIntent = paymentService.createPaymentIntent(request.getBookingId());

            Map<String, Object> response = new HashMap<>();
            response.put("clientSecret", paymentIntent.getClientSecret());
            response.put("paymentIntentId", paymentIntent.getId());
            response.put("amount", paymentIntent.getAmount());
            response.put("currency", paymentIntent.getCurrency());

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            logger.error("Stripe error creating payment intent: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to create payment intent: " + e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("Error creating payment intent: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Create additional charge (damage, penalties, etc.)
     */
    @PostMapping("/create-additional-charge")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> createAdditionalCharge(@Valid @RequestBody CreateAdditionalChargeRequest request,
                                                  @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            PaymentIntent paymentIntent = paymentService.createAdditionalChargeIntent(
                request.getBookingId(),
                request.getAmount(),
                request.getPaymentType(),
                request.getDescription()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("clientSecret", paymentIntent.getClientSecret());
            response.put("paymentIntentId", paymentIntent.getId());
            response.put("amount", paymentIntent.getAmount());
            response.put("currency", paymentIntent.getCurrency());

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            logger.error("Stripe error creating additional charge: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to create additional charge: " + e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("Error creating additional charge: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Process refund
     */
    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPPORT')")
    public ResponseEntity<?> processRefund(@PathVariable Long paymentId,
                                         @Valid @RequestBody ProcessRefundRequest request,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Refund refund = paymentService.processRefund(
                paymentId,
                request.getAmount(),
                request.getReason()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("refundId", refund.getId());
            response.put("amount", refund.getAmount() / 100.0); // Convert back from cents
            response.put("status", refund.getStatus());
            response.put("reason", refund.getReason());

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            logger.error("Stripe error processing refund: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to process refund: " + e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("Error processing refund: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Release security deposit
     */
    @PostMapping("/release-deposit/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> releaseSecurityDeposit(@PathVariable Long bookingId,
                                                   @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            paymentService.releaseSecurityDeposit(bookingId);

            return ResponseEntity.ok(Map.of("message", "Security deposit released successfully"));

        } catch (StripeException e) {
            logger.error("Stripe error releasing security deposit: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to release security deposit: " + e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("Error releasing security deposit: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get payments for booking
     */
    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Payment>> getBookingPayments(@PathVariable Long bookingId,
                                                           @AuthenticationPrincipal UserPrincipal userPrincipal) {
        // TODO: Add authorization check to ensure user owns the booking or is admin
        List<Payment> payments = paymentService.getPaymentsByBooking(bookingId);
        return ResponseEntity.ok(payments);
    }

    /**
     * Get payment statistics (admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentService.PaymentStatistics> getPaymentStatistics() {
        PaymentService.PaymentStatistics stats = paymentService.getPaymentStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Stripe webhook handler
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
                                                     @RequestHeader("Stripe-Signature") String sigHeader,
                                                     HttpServletRequest request) {
        
        logger.debug("Received Stripe webhook");

        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            logger.error("Invalid signature for Stripe webhook: {}", e.getMessage());
            return ResponseEntity.status(400).body("Invalid signature");
        } catch (Exception e) {
            logger.error("Error parsing Stripe webhook: {}", e.getMessage());
            return ResponseEntity.status(400).body("Invalid payload");
        }

        logger.info("Processing Stripe webhook event: {}", event.getType());

        // Handle the event
        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentIntentSucceeded(event);
                break;
            case "payment_intent.payment_failed":
                handlePaymentIntentFailed(event);
                break;
            case "payment_intent.canceled":
                handlePaymentIntentCanceled(event);
                break;
            case "charge.dispute.created":
                handleChargeDisputeCreated(event);
                break;
            default:
                logger.debug("Unhandled event type: {}", event.getType());
        }

        return ResponseEntity.ok("Success");
    }

    /**
     * Handle successful payment intent
     */
    private void handlePaymentIntentSucceeded(Event event) {
        try {
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (paymentIntent != null) {
                Map<String, Object> paymentData = new HashMap<>();
                paymentData.put("amount_received", paymentIntent.getAmountReceived());
                paymentData.put("currency", paymentIntent.getCurrency());
                paymentData.put("payment_method", paymentIntent.getPaymentMethod());
                
                paymentService.handlePaymentSuccess(paymentIntent.getId(), paymentData);
                logger.info("Successfully processed payment_intent.succeeded for: {}", paymentIntent.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling payment_intent.succeeded: {}", e.getMessage());
        }
    }

    /**
     * Handle failed payment intent
     */
    private void handlePaymentIntentFailed(Event event) {
        try {
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (paymentIntent != null) {
                String failureReason = paymentIntent.getLastPaymentError() != null ? 
                                     paymentIntent.getLastPaymentError().getMessage() : "Unknown error";
                
                paymentService.handlePaymentFailure(paymentIntent.getId(), failureReason);
                logger.info("Successfully processed payment_intent.payment_failed for: {}", paymentIntent.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling payment_intent.payment_failed: {}", e.getMessage());
        }
    }

    /**
     * Handle canceled payment intent
     */
    private void handlePaymentIntentCanceled(Event event) {
        try {
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (paymentIntent != null) {
                paymentService.handlePaymentFailure(paymentIntent.getId(), "Payment canceled");
                logger.info("Successfully processed payment_intent.canceled for: {}", paymentIntent.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling payment_intent.canceled: {}", e.getMessage());
        }
    }

    /**
     * Handle charge dispute created
     */
    private void handleChargeDisputeCreated(Event event) {
        try {
            // Handle dispute creation - mark payment as disputed
            logger.warn("Charge dispute created: {}", event.getId());
            // TODO: Implement dispute handling logic
        } catch (Exception e) {
            logger.error("Error handling charge.dispute.created: {}", e.getMessage());
        }
    }

    // Request DTOs
    public static class CreatePaymentIntentRequest {
        @NotNull
        private Long bookingId;

        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    }

    public static class CreateAdditionalChargeRequest {
        @NotNull
        private Long bookingId;
        @NotNull
        private BigDecimal amount;
        @NotNull
        private com.bikerental.model.enums.PaymentType paymentType;
        private String description;

        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public com.bikerental.model.enums.PaymentType getPaymentType() { return paymentType; }
        public void setPaymentType(com.bikerental.model.enums.PaymentType paymentType) { this.paymentType = paymentType; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ProcessRefundRequest {
        @NotNull
        private BigDecimal amount;
        private String reason;

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
