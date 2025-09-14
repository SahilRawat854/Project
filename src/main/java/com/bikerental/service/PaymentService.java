package com.bikerental.service;

import com.bikerental.model.Booking;
import com.bikerental.model.Payment;
import com.bikerental.model.enums.PaymentStatus;
import com.bikerental.model.enums.PaymentType;
import com.bikerental.repository.BookingRepository;
import com.bikerental.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for handling payment operations with Stripe.
 */
@Service
@Transactional
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingService bookingService;

    @Value("${app.payment.stripe.secret-key}")
    private String stripeSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
        logger.info("Stripe API initialized");
    }

    /**
     * Create payment intent for booking
     */
    public PaymentIntent createPaymentIntent(Long bookingId) throws StripeException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        // Calculate total amount (rental + security deposit)
        BigDecimal totalAmount = booking.getTotalAmount().add(booking.getSecurityDeposit());
        
        // Convert to cents for Stripe
        long amountInCents = totalAmount.multiply(new BigDecimal("100")).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("usd")
                .setDescription("Bike Rental - Booking #" + bookingId)
                .putMetadata("booking_id", bookingId.toString())
                .putMetadata("user_id", booking.getUser().getId().toString())
                .putMetadata("bike_id", booking.getBike().getId().toString())
                .setAutomaticPaymentMethods(
                    PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                        .setEnabled(true)
                        .build()
                )
                .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);

        // Create payment record
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(totalAmount);
        payment.setCurrency("USD");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentType(PaymentType.RENTAL);
        payment.setProvider("stripe");
        payment.setProviderReference(paymentIntent.getId());
        payment.setDescription("Bike rental payment for booking #" + bookingId);
        payment.setCustomerEmail(booking.getUser().getEmail());

        paymentRepository.save(payment);

        logger.info("Created payment intent {} for booking {}", paymentIntent.getId(), bookingId);
        
        return paymentIntent;
    }

    /**
     * Handle successful payment
     */
    public void handlePaymentSuccess(String paymentIntentId, Map<String, Object> paymentData) {
        Optional<Payment> paymentOpt = paymentRepository.findByProviderReference(paymentIntentId);
        
        if (paymentOpt.isEmpty()) {
            logger.error("Payment not found for payment intent: {}", paymentIntentId);
            return;
        }

        Payment payment = paymentOpt.get();
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setProviderResponse(paymentData.toString());
        
        // Extract payment method details if available
        if (paymentData.containsKey("payment_method")) {
            Map<String, Object> paymentMethod = (Map<String, Object>) paymentData.get("payment_method");
            payment.setPaymentMethod((String) paymentMethod.get("type"));
            
            if (paymentMethod.containsKey("card")) {
                Map<String, Object> card = (Map<String, Object>) paymentMethod.get("card");
                payment.setCardLastFour((String) card.get("last4"));
                payment.setCardBrand((String) card.get("brand"));
            }
        }

        paymentRepository.save(payment);

        // Confirm the booking
        bookingService.confirmBooking(payment.getBooking().getId());

        logger.info("Payment {} completed successfully for booking {}", 
                   paymentIntentId, payment.getBooking().getId());
    }

    /**
     * Handle failed payment
     */
    public void handlePaymentFailure(String paymentIntentId, String failureReason) {
        Optional<Payment> paymentOpt = paymentRepository.findByProviderReference(paymentIntentId);
        
        if (paymentOpt.isEmpty()) {
            logger.error("Payment not found for payment intent: {}", paymentIntentId);
            return;
        }

        Payment payment = paymentOpt.get();
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(failureReason);

        paymentRepository.save(payment);

        logger.warn("Payment {} failed for booking {}: {}", 
                   paymentIntentId, payment.getBooking().getId(), failureReason);
    }

    /**
     * Process refund
     */
    public Refund processRefund(Long paymentId, BigDecimal refundAmount, String reason) throws StripeException {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new RuntimeException("Cannot refund payment that is not completed");
        }

        if (refundAmount.compareTo(payment.getRemainingRefundableAmount()) > 0) {
            throw new RuntimeException("Refund amount exceeds remaining refundable amount");
        }

        // Convert to cents for Stripe
        long refundAmountInCents = refundAmount.multiply(new BigDecimal("100")).longValue();

        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(payment.getProviderReference())
                .setAmount(refundAmountInCents)
                .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
                .putMetadata("original_payment_id", paymentId.toString())
                .putMetadata("refund_reason", reason)
                .build();

        Refund refund = Refund.create(params);

        // Update payment record
        payment.setRefundedAmount(payment.getRefundedAmount().add(refundAmount));
        payment.setRefundReference(refund.getId());
        
        if (payment.isFullyRefunded()) {
            payment.setStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }

        paymentRepository.save(payment);

        logger.info("Processed refund {} of ${} for payment {}", 
                   refund.getId(), refundAmount, paymentId);

        return refund;
    }

    /**
     * Create payment for additional charges (damage, penalties, etc.)
     */
    public PaymentIntent createAdditionalChargeIntent(Long bookingId, BigDecimal amount, 
                                                    PaymentType paymentType, String description) throws StripeException {
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        // Convert to cents for Stripe
        long amountInCents = amount.multiply(new BigDecimal("100")).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("usd")
                .setDescription(description)
                .putMetadata("booking_id", bookingId.toString())
                .putMetadata("charge_type", paymentType.name())
                .setAutomaticPaymentMethods(
                    PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                        .setEnabled(true)
                        .build()
                )
                .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);

        // Create payment record
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(amount);
        payment.setCurrency("USD");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentType(paymentType);
        payment.setProvider("stripe");
        payment.setProviderReference(paymentIntent.getId());
        payment.setDescription(description);
        payment.setCustomerEmail(booking.getUser().getEmail());

        paymentRepository.save(payment);

        logger.info("Created additional charge intent {} for booking {}: ${} ({})", 
                   paymentIntent.getId(), bookingId, amount, paymentType);

        return paymentIntent;
    }

    /**
     * Get payment by booking
     */
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    /**
     * Get payment by provider reference
     */
    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentByProviderReference(String providerReference) {
        return paymentRepository.findByProviderReference(providerReference);
    }

    /**
     * Get revenue statistics
     */
    @Transactional(readOnly = true)
    public PaymentStatistics getPaymentStatistics() {
        Object[] stats = paymentRepository.getPaymentStatistics(java.time.LocalDateTime.now().minusDays(30));
        
        return new PaymentStatistics(
            ((Number) stats[0]).longValue(),   // totalPayments
            ((Number) stats[1]).longValue(),   // successfulPayments
            ((Number) stats[2]).longValue(),   // failedPayments
            ((Number) stats[3]).doubleValue()  // avgPaymentAmount
        );
    }

    /**
     * Release security deposit
     */
    public void releaseSecurityDeposit(Long bookingId) throws StripeException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        // Find the original payment
        List<Payment> payments = paymentRepository.findSuccessfulPaymentsByBooking(bookingId);
        
        if (payments.isEmpty()) {
            throw new RuntimeException("No successful payments found for booking");
        }

        Payment originalPayment = payments.get(0); // Get the first successful payment
        
        // Refund the security deposit
        processRefund(originalPayment.getId(), booking.getSecurityDeposit(), 
                     "Security deposit release");

        logger.info("Released security deposit of ${} for booking {}", 
                   booking.getSecurityDeposit(), bookingId);
    }

    /**
     * Payment statistics data class
     */
    public static class PaymentStatistics {
        private final long totalPayments;
        private final long successfulPayments;
        private final long failedPayments;
        private final double avgPaymentAmount;

        public PaymentStatistics(long totalPayments, long successfulPayments, 
                               long failedPayments, double avgPaymentAmount) {
            this.totalPayments = totalPayments;
            this.successfulPayments = successfulPayments;
            this.failedPayments = failedPayments;
            this.avgPaymentAmount = avgPaymentAmount;
        }

        // Getters
        public long getTotalPayments() { return totalPayments; }
        public long getSuccessfulPayments() { return successfulPayments; }
        public long getFailedPayments() { return failedPayments; }
        public double getAvgPaymentAmount() { return avgPaymentAmount; }
        public double getSuccessRate() { 
            return totalPayments > 0 ? (double) successfulPayments / totalPayments * 100 : 0;
        }
    }
}
