package com.bikerental.service;

import com.bikerental.model.User;
import com.bikerental.model.enums.BikeStatus;
import com.bikerental.model.enums.Role;
import com.bikerental.model.enums.VerificationStatus;
import com.bikerental.repository.BikeRepository;
import com.bikerental.repository.BookingRepository;
import com.bikerental.repository.PaymentRepository;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for admin operations and analytics.
 */
@Service
@Transactional
public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Get users with filtering and pagination
     */
    @Transactional(readOnly = true)
    public Page<User> getUsers(Pageable pageable, VerificationStatus status, Role role, String search) {
        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("verificationStatus"), status));
            }

            if (role != null) {
                predicates.add(criteriaBuilder.equal(root.get("role"), role));
            }

            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("fullName")), searchPattern);
                Predicate emailPredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")), searchPattern);
                Predicate phonePredicate = criteriaBuilder.like(
                    root.get("phone"), searchPattern);
                
                predicates.add(criteriaBuilder.or(namePredicate, emailPredicate, phonePredicate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return userRepository.findAll(spec, pageable);
    }

    /**
     * Get full user details with related data
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserFullDetails(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Map<String, Object> details = new HashMap<>();
        details.put("user", user);
        details.put("documents", user.getDocuments());
        details.put("bookingCount", bookingRepository.countByUserId(userId));
        details.put("totalSpent", paymentRepository.getTotalAmountByUserId(userId));
        details.put("activeBookings", bookingRepository.findActiveBookingsByUser(userId));
        details.put("recentBookings", bookingRepository.findRecentBookingsByUser(userId, PageRequest.of(0, 10)));

        return details;
    }

    /**
     * Update user status (active/inactive)
     */
    public void updateUserStatus(Long userId, boolean active, String reason, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        user.setIsActive(active);
        userRepository.save(user);

        // Log the action
        logAdminAction(adminId, "UPDATE_USER_STATUS", 
                      "Updated user " + userId + " status to " + (active ? "active" : "inactive") + 
                      (reason != null ? ". Reason: " + reason : ""));

        logger.info("User {} status updated to {} by admin {}", userId, active ? "active" : "inactive", adminId);
    }

    /**
     * Update user role
     */
    public void updateUserRole(Long userId, Role newRole, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Role oldRole = user.getRole();
        user.setRole(newRole);
        userRepository.save(user);

        // Log the action
        logAdminAction(adminId, "UPDATE_USER_ROLE", 
                      "Updated user " + userId + " role from " + oldRole + " to " + newRole);

        logger.info("User {} role updated from {} to {} by admin {}", userId, oldRole, newRole, adminId);
    }

    /**
     * Get booking analytics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getBookingAnalytics(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        Map<String, Object> analytics = new HashMap<>();
        
        // Basic stats
        long totalBookings = bookingRepository.countBookingsAfter(startDate);
        long completedBookings = bookingRepository.countCompletedBookingsAfter(startDate);
        long cancelledBookings = bookingRepository.countCancelledBookingsAfter(startDate);
        long activeBookings = bookingRepository.countActiveBookings();

        analytics.put("totalBookings", totalBookings);
        analytics.put("completedBookings", completedBookings);
        analytics.put("cancelledBookings", cancelledBookings);
        analytics.put("activeBookings", activeBookings);
        analytics.put("completionRate", totalBookings > 0 ? (double) completedBookings / totalBookings * 100 : 0);

        // Daily breakdown
        analytics.put("dailyBookings", bookingRepository.getDailyBookingCounts(startDate));
        
        // Popular time slots
        analytics.put("popularTimeSlots", bookingRepository.getPopularTimeSlots(startDate));
        
        // Booking types distribution
        analytics.put("bookingTypeDistribution", bookingRepository.getBookingTypeDistribution(startDate));

        return analytics;
    }

    /**
     * Get revenue analytics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRevenueAnalytics(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        Map<String, Object> analytics = new HashMap<>();
        
        // Revenue stats
        Object[] revenueStats = paymentRepository.getRevenueStatistics(startDate);
        analytics.put("totalRevenue", revenueStats[0]);
        analytics.put("averageBookingValue", revenueStats[1]);
        analytics.put("totalRefunds", revenueStats[2]);
        analytics.put("netRevenue", revenueStats[3]);

        // Daily revenue
        analytics.put("dailyRevenue", paymentRepository.getDailyRevenue(startDate));
        
        // Revenue by payment type
        analytics.put("revenueByPaymentType", paymentRepository.getRevenueByPaymentType(startDate));
        
        // Top earning bikes
        analytics.put("topEarningBikes", bookingRepository.getTopEarningBikes(startDate, PageRequest.of(0, 10)));

        return analytics;
    }

    /**
     * Get bike utilization analytics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getBikeUtilizationAnalytics(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        Map<String, Object> analytics = new HashMap<>();
        
        // Utilization stats
        long totalBikes = bikeRepository.count();
        long activeBikes = bikeRepository.countByStatusIn(List.of("RENTED", "RESERVED"));
        long availableBikes = bikeRepository.countByStatus(BikeStatus.AVAILABLE);
        long maintenanceBikes = bikeRepository.countByStatus(BikeStatus.MAINTENANCE);

        analytics.put("totalBikes", totalBikes);
        analytics.put("activeBikes", activeBikes);
        analytics.put("availableBikes", availableBikes);
        analytics.put("maintenanceBikes", maintenanceBikes);
        analytics.put("utilizationRate", totalBikes > 0 ? (double) activeBikes / totalBikes * 100 : 0);

        // Most popular bikes
        analytics.put("mostPopularBikes", bookingRepository.getMostPopularBikes(startDate, PageRequest.of(0, 10)));
        
        // Bike type distribution
        analytics.put("bikeTypeDistribution", bikeRepository.getBikeTypeDistribution());
        
        // Average rental duration
        analytics.put("averageRentalDuration", bookingRepository.getAverageRentalDuration(startDate));

        return analytics;
    }

    /**
     * Get system health status
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // Database health
        try {
            userRepository.count();
            health.put("database", "healthy");
        } catch (Exception e) {
            health.put("database", "unhealthy");
            logger.error("Database health check failed", e);
        }

        // Recent activity
        long recentUsers = userRepository.countUsersCreatedAfter(LocalDateTime.now().minusDays(1));
        long recentBookings = bookingRepository.countBookingsAfter(LocalDateTime.now().minusDays(1));
        
        health.put("recentUsers", recentUsers);
        health.put("recentBookings", recentBookings);
        health.put("systemLoad", getSystemLoad());
        health.put("lastUpdated", LocalDateTime.now());

        return health;
    }

    /**
     * Get recent system activity
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRecentActivity() {
        return getRecentActivity(20);
    }

    /**
     * Get recent system activity with limit
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRecentActivity(int limit) {
        Map<String, Object> activity = new HashMap<>();
        
        activity.put("recentUsers", userRepository.findRecentUsers(PageRequest.of(0, limit)));
        activity.put("recentBookings", bookingRepository.findRecentBookings(PageRequest.of(0, limit)));
        activity.put("recentPayments", paymentRepository.findRecentPayments(PageRequest.of(0, limit)));
        activity.put("pendingVerifications", userRepository.findPendingVerifications(PageRequest.of(0, limit)));

        return activity;
    }

    /**
     * Get audit logs with filtering
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAuditLogs(Pageable pageable, String action, Long userId) {
        // This would require an AuditLog entity and repository
        // For now, return placeholder data
        Map<String, Object> auditLogs = new HashMap<>();
        auditLogs.put("logs", new ArrayList<>());
        auditLogs.put("totalElements", 0);
        auditLogs.put("totalPages", 0);
        auditLogs.put("currentPage", pageable.getPageNumber());
        
        return auditLogs;
    }

    /**
     * Broadcast notification to all users
     */
    public void broadcastNotification(String title, String message, String type, Long adminId) {
        // This would send notifications to all users
        // For now, just log the action
        logAdminAction(adminId, "BROADCAST_NOTIFICATION", 
                      "Broadcast notification: " + title + " - " + message);
        
        logger.info("Admin {} broadcast notification: {}", adminId, title);
    }

    /**
     * Log admin action (placeholder - would use AuditLog entity)
     */
    private void logAdminAction(Long adminId, String action, String details) {
        // This would create an AuditLog entry
        logger.info("Admin action - User: {}, Action: {}, Details: {}", adminId, action, details);
    }

    /**
     * Get system load (placeholder implementation)
     */
    private String getSystemLoad() {
        // This would get actual system metrics
        // For now, return a placeholder
        return "normal";
    }
}
