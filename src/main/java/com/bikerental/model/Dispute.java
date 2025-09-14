package com.bikerental.model;

import com.bikerental.model.enums.DisputeStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dispute entity for handling customer complaints and issues.
 */
@Entity
@Table(name = "disputes", indexes = {
    @Index(name = "idx_booking_id", columnList = "booking_id"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class Dispute extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "Booking is required")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @NotBlank(message = "Issue description is required")
    @Column(name = "issue_text", nullable = false, columnDefinition = "TEXT")
    private String issueText;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DisputeStatus status = DisputeStatus.OPEN;

    @Column(name = "category")
    private String category; // billing, service, damage, other

    @Column(name = "priority")
    private String priority; // low, medium, high, urgent

    @Column(name = "resolution_text", columnDefinition = "TEXT")
    private String resolutionText;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "escalated_at")
    private LocalDateTime escalatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_to")
    private User escalatedTo;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    @Column(name = "compensation_amount", precision = 10, scale = 2)
    private BigDecimal compensationAmount = BigDecimal.ZERO;

    @Column(name = "penalty_waived", precision = 10, scale = 2)
    private BigDecimal penaltyWaived = BigDecimal.ZERO;

    @Column(name = "evidence_photos")
    private String evidencePhotos; // Comma-separated photo paths

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "customer_satisfaction_rating")
    private Integer customerSatisfactionRating; // 1-5 scale

    @Column(name = "follow_up_required")
    private Boolean followUpRequired = false;

    @Column(name = "follow_up_date")
    private LocalDateTime followUpDate;

    // Constructors
    public Dispute() {}

    public Dispute(Booking booking, User user, String issueText, String category) {
        this.booking = booking;
        this.user = user;
        this.issueText = issueText;
        this.category = category;
    }

    // Helper methods
    public boolean isOpen() {
        return status == DisputeStatus.OPEN || status == DisputeStatus.IN_PROGRESS;
    }

    public boolean isResolved() {
        return status == DisputeStatus.RESOLVED;
    }

    public boolean isEscalated() {
        return status == DisputeStatus.ESCALATED;
    }

    public void resolve(User resolvedBy, String resolutionText) {
        this.status = DisputeStatus.RESOLVED;
        this.resolvedBy = resolvedBy;
        this.resolutionText = resolutionText;
        this.resolvedAt = LocalDateTime.now();
    }

    public void escalate(User escalatedTo) {
        this.status = DisputeStatus.ESCALATED;
        this.escalatedTo = escalatedTo;
        this.escalatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getIssueText() {
        return issueText;
    }

    public void setIssueText(String issueText) {
        this.issueText = issueText;
    }

    public DisputeStatus getStatus() {
        return status;
    }

    public void setStatus(DisputeStatus status) {
        this.status = status;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getResolutionText() {
        return resolutionText;
    }

    public void setResolutionText(String resolutionText) {
        this.resolutionText = resolutionText;
    }

    public User getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(User resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(LocalDateTime escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public User getEscalatedTo() {
        return escalatedTo;
    }

    public void setEscalatedTo(User escalatedTo) {
        this.escalatedTo = escalatedTo;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BigDecimal getCompensationAmount() {
        return compensationAmount;
    }

    public void setCompensationAmount(BigDecimal compensationAmount) {
        this.compensationAmount = compensationAmount;
    }

    public BigDecimal getPenaltyWaived() {
        return penaltyWaived;
    }

    public void setPenaltyWaived(BigDecimal penaltyWaived) {
        this.penaltyWaived = penaltyWaived;
    }

    public String getEvidencePhotos() {
        return evidencePhotos;
    }

    public void setEvidencePhotos(String evidencePhotos) {
        this.evidencePhotos = evidencePhotos;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Integer getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public Boolean getFollowUpRequired() {
        return followUpRequired;
    }

    public void setFollowUpRequired(Boolean followUpRequired) {
        this.followUpRequired = followUpRequired;
    }

    public LocalDateTime getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDateTime followUpDate) {
        this.followUpDate = followUpDate;
    }

    @Override
    public String toString() {
        return "Dispute{" +
                "id=" + getId() +
                ", booking=" + (booking != null ? booking.getId() : null) +
                ", user=" + (user != null ? user.getEmail() : null) +
                ", status=" + status +
                ", category='" + category + '\'' +
                '}';
    }
}
