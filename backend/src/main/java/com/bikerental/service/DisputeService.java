package com.bikerental.service;

import com.bikerental.model.Booking;
import com.bikerental.model.Dispute;
import com.bikerental.model.User;
import com.bikerental.model.enums.DisputeStatus;
import com.bikerental.repository.BookingRepository;
import com.bikerental.repository.DisputeRepository;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for handling disputes and resolutions.
 */
@Service
@Transactional
public class DisputeService {
    private static final Logger logger = LoggerFactory.getLogger(DisputeService.class);

    @Autowired
    private DisputeRepository disputeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Raise a new dispute
     */
    public Dispute raiseDispute(Long bookingId, Long userId, String issueText) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Validate that user can raise dispute for this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("User can only raise disputes for their own bookings");
        }

        // Check if dispute already exists for this booking
        if (disputeRepository.existsByBookingId(bookingId)) {
            throw new RuntimeException("Dispute already exists for this booking");
        }

        Dispute dispute = new Dispute();
        dispute.setBooking(booking);
        dispute.setUser(user);
        dispute.setIssueText(issueText);
        dispute.setStatus(DisputeStatus.OPEN);

        Dispute savedDispute = disputeRepository.save(dispute);
        logger.info("Dispute {} raised by user {} for booking {}", savedDispute.getId(), userId, bookingId);

        // Send notification to admins
        notificationService.sendDisputeRaisedNotification(savedDispute);

        return savedDispute;
    }

    /**
     * Update dispute status and resolution
     */
    public void updateDispute(Long disputeId, DisputeStatus status, String resolutionText, Long resolvedBy) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found: " + disputeId));

        dispute.setStatus(status);
        dispute.setResolutionText(resolutionText);
        User resolvedByUser = userRepository.findById(resolvedBy)
                .orElseThrow(() -> new RuntimeException("User not found: " + resolvedBy));
        dispute.setResolvedBy(resolvedByUser);
        dispute.setResolvedAt(LocalDateTime.now());

        disputeRepository.save(dispute);
        logger.info("Dispute {} updated to status {} by user {}", disputeId, status, resolvedBy);

        // Send notification to user
        notificationService.sendDisputeUpdateNotification(dispute);
    }

    /**
     * Get disputes by user
     */
    @Transactional(readOnly = true)
    public Page<Dispute> getUserDisputes(Long userId, Pageable pageable) {
        return disputeRepository.findByUserId(userId, pageable);
    }

    /**
     * Get all disputes with filtering
     */
    @Transactional(readOnly = true)
    public Page<Dispute> getAllDisputes(Pageable pageable, DisputeStatus status) {
        if (status != null) {
            return disputeRepository.findByStatus(status, pageable);
        }
        return disputeRepository.findAll(pageable);
    }

    /**
     * Get dispute by ID
     */
    @Transactional(readOnly = true)
    public Optional<Dispute> findById(Long id) {
        return disputeRepository.findById(id);
    }

    /**
     * Get open disputes count
     */
    @Transactional(readOnly = true)
    public long getOpenDisputesCount() {
        return disputeRepository.countByStatus(DisputeStatus.OPEN);
    }
}
