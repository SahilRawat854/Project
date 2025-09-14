package com.bikerental.controller;

import com.bikerental.model.User;
import com.bikerental.model.enums.Role;
import com.bikerental.model.enums.VerificationStatus;
import com.bikerental.security.CustomUserDetailsService.UserPrincipal;
import com.bikerental.service.AdminService;
import com.bikerental.service.BookingService;
import com.bikerental.service.PaymentService;
import com.bikerental.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for admin operations.
 * Handles user management, analytics, and system administration.
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PaymentService paymentService;

    /**
     * Get admin dashboard analytics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardAnalytics() {
        try {
            // Get system statistics
            BookingService.BookingStatistics bookingStats = bookingService.getBookingStatistics();
            PaymentService.PaymentStatistics paymentStats = paymentService.getPaymentStatistics();
            
            Map<String, Object> analytics = new HashMap<>();
            analytics.put("bookingStatistics", bookingStats);
            analytics.put("paymentStatistics", paymentStats);
            analytics.put("systemHealth", adminService.getSystemHealth());
            analytics.put("recentActivity", adminService.getRecentActivity());

            return ResponseEntity.ok(analytics);

        } catch (Exception e) {
            logger.error("Error getting dashboard analytics: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to load dashboard analytics"));
        }
    }

    /**
     * Get all users with pagination and filtering
     */
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> users = adminService.getUsers(pageable, status, role, search);
        return ResponseEntity.ok(users);
    }

    /**
     * Get user details by ID
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUserDetails(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

            Map<String, Object> userDetails = adminService.getUserFullDetails(userId);
            return ResponseEntity.ok(userDetails);

        } catch (RuntimeException e) {
            logger.error("Error getting user details: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Verify user account
     */
    @PostMapping("/users/{userId}/verify")
    public ResponseEntity<?> verifyUser(@PathVariable Long userId,
                                      @Valid @RequestBody VerifyUserRequest request,
                                      @AuthenticationPrincipal UserPrincipal admin) {
        try {
            userService.verifyUser(userId, request.isApproved(), request.getReason(), admin.getId());
            
            String action = request.isApproved() ? "approved" : "rejected";
            return ResponseEntity.ok(Map.of("message", "User verification " + action + " successfully"));

        } catch (RuntimeException e) {
            logger.error("Error verifying user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update user status (activate/deactivate)
     */
    @PostMapping("/users/{userId}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId,
                                             @Valid @RequestBody UpdateUserStatusRequest request,
                                             @AuthenticationPrincipal UserPrincipal admin) {
        try {
            adminService.updateUserStatus(userId, request.isActive(), request.getReason(), admin.getId());
            
            String action = request.isActive() ? "activated" : "deactivated";
            return ResponseEntity.ok(Map.of("message", "User " + action + " successfully"));

        } catch (RuntimeException e) {
            logger.error("Error updating user {} status: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update user role
     */
    @PostMapping("/users/{userId}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long userId,
                                           @Valid @RequestBody UpdateUserRoleRequest request,
                                           @AuthenticationPrincipal UserPrincipal admin) {
        try {
            adminService.updateUserRole(userId, request.getRole(), admin.getId());
            
            return ResponseEntity.ok(Map.of("message", "User role updated successfully"));

        } catch (RuntimeException e) {
            logger.error("Error updating user {} role: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get booking analytics
     */
    @GetMapping("/analytics/bookings")
    public ResponseEntity<?> getBookingAnalytics(
            @RequestParam(required = false, defaultValue = "30") int days) {
        try {
            Map<String, Object> analytics = adminService.getBookingAnalytics(days);
            return ResponseEntity.ok(analytics);

        } catch (Exception e) {
            logger.error("Error getting booking analytics: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to load booking analytics"));
        }
    }

    /**
     * Get revenue analytics
     */
    @GetMapping("/analytics/revenue")
    public ResponseEntity<?> getRevenueAnalytics(
            @RequestParam(required = false, defaultValue = "30") int days) {
        try {
            Map<String, Object> analytics = adminService.getRevenueAnalytics(days);
            return ResponseEntity.ok(analytics);

        } catch (Exception e) {
            logger.error("Error getting revenue analytics: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to load revenue analytics"));
        }
    }

    /**
     * Get bike utilization analytics
     */
    @GetMapping("/analytics/bikes")
    public ResponseEntity<?> getBikeAnalytics(
            @RequestParam(required = false, defaultValue = "30") int days) {
        try {
            Map<String, Object> analytics = adminService.getBikeUtilizationAnalytics(days);
            return ResponseEntity.ok(analytics);

        } catch (Exception e) {
            logger.error("Error getting bike analytics: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to load bike analytics"));
        }
    }

    /**
     * Get system health status
     */
    @GetMapping("/system/health")
    public ResponseEntity<?> getSystemHealth() {
        try {
            Map<String, Object> health = adminService.getSystemHealth();
            return ResponseEntity.ok(health);

        } catch (Exception e) {
            logger.error("Error getting system health: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to get system health"));
        }
    }

    /**
     * Get recent system activity
     */
    @GetMapping("/system/activity")
    public ResponseEntity<?> getRecentActivity(
            @RequestParam(defaultValue = "50") int limit) {
        try {
            Map<String, Object> activity = adminService.getRecentActivity(limit);
            return ResponseEntity.ok(activity);

        } catch (Exception e) {
            logger.error("Error getting recent activity: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to get recent activity"));
        }
    }

    /**
     * Export data (CSV/Excel)
     */
    @GetMapping("/export/{dataType}")
    public ResponseEntity<?> exportData(@PathVariable String dataType,
                                      @RequestParam(required = false) String format) {
        try {
            // This would generate and return CSV/Excel files
            // For now, just return a success message
            return ResponseEntity.ok(Map.of(
                "message", "Export initiated for " + dataType,
                "format", format != null ? format : "csv"
            ));

        } catch (Exception e) {
            logger.error("Error exporting data: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to export data"));
        }
    }

    /**
     * Get audit logs
     */
    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            Map<String, Object> auditLogs = adminService.getAuditLogs(pageable, action, userId);
            return ResponseEntity.ok(auditLogs);

        } catch (Exception e) {
            logger.error("Error getting audit logs: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to get audit logs"));
        }
    }

    /**
     * Send system notification to all users
     */
    @PostMapping("/notifications/broadcast")
    public ResponseEntity<?> broadcastNotification(
            @Valid @RequestBody BroadcastNotificationRequest request,
            @AuthenticationPrincipal UserPrincipal admin) {
        try {
            adminService.broadcastNotification(
                request.getTitle(),
                request.getMessage(),
                request.getNotificationType(),
                admin.getId()
            );

            return ResponseEntity.ok(Map.of("message", "Notification broadcast successfully"));

        } catch (Exception e) {
            logger.error("Error broadcasting notification: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to broadcast notification"));
        }
    }

    // Request DTOs
    public static class VerifyUserRequest {
        @NotNull
        private boolean approved;
        private String reason;

        public boolean isApproved() { return approved; }
        public void setApproved(boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class UpdateUserStatusRequest {
        @NotNull
        private boolean active;
        private String reason;

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class UpdateUserRoleRequest {
        @NotNull
        private Role role;

        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
    }

    public static class BroadcastNotificationRequest {
        @NotNull
        private String title;
        @NotNull
        private String message;
        private String notificationType = "SYSTEM";

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getNotificationType() { return notificationType; }
        public void setNotificationType(String notificationType) { this.notificationType = notificationType; }
    }
}
