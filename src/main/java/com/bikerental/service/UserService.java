package com.bikerental.service;

import com.bikerental.model.User;
import com.bikerental.model.enums.Role;
import com.bikerental.model.enums.VerificationStatus;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for User entity operations.
 * Handles user registration, authentication, and profile management.
 */
@Service
@Transactional
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int ACCOUNT_LOCK_DURATION_MINUTES = 30;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private NotificationService notificationService;

    /**
     * Register a new user
     */
    public User registerUser(String email, String phone, String password, 
                           String firstName, String lastName) {
        logger.info("Registering new user with email: {}", email);

        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone number already exists: " + phone);
        }

        // Create new user
        User user = new User();
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(Role.ROLE_USER);
        user.setVerificationStatus(VerificationStatus.UNVERIFIED);
        user.setIsActive(true);
        user.setTermsAccepted(true);
        user.setTermsAcceptedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", savedUser.getId());

        // Send welcome notification
        notificationService.sendWelcomeNotification(savedUser);

        return savedUser;
    }

    /**
     * Find user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Find user by ID
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Find user by email or phone
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmailOrPhone(String emailOrPhone) {
        return userRepository.findByEmailOrPhone(emailOrPhone);
    }

    /**
     * Update user profile
     */
    public User updateProfile(Long userId, String firstName, String lastName, String phone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Check if phone number is already taken by another user
        if (phone != null && !phone.equals(user.getPhone())) {
            if (userRepository.existsByPhone(phone)) {
                throw new RuntimeException("Phone number already exists: " + phone);
            }
        }

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);

        return userRepository.save(user);
    }

    /**
     * Change user password
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Invalid old password");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        logger.info("Password changed for user: {}", user.getEmail());
    }

    /**
     * Reset password with token
     */
    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);

        userRepository.save(user);
        logger.info("Password reset for user: {}", email);
    }

    /**
     * Update last login time
     */
    public void updateLastLogin(Long userId) {
        userRepository.updateLastLogin(userId, LocalDateTime.now());
    }

    /**
     * Handle failed login attempt
     */
    public void handleFailedLogin(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            int attempts = user.getFailedLoginAttempts() + 1;
            
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                // Lock account
                LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(ACCOUNT_LOCK_DURATION_MINUTES);
                userRepository.lockUserAccount(user.getId(), lockUntil);
                logger.warn("Account locked for user: {} due to {} failed attempts", email, attempts);
                
                // Send security notification
                notificationService.sendAccountLockedNotification(user, lockUntil);
            } else {
                userRepository.updateFailedLoginAttempts(user.getId(), attempts);
            }
        }
    }

    /**
     * Handle successful login
     */
    public void handleSuccessfulLogin(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            userRepository.updateFailedLoginAttempts(user.getId(), 0);
            userRepository.updateLastLogin(user.getId(), LocalDateTime.now());
        }
    }

    /**
     * Update user verification status
     */
    public void updateVerificationStatus(Long userId, VerificationStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        VerificationStatus oldStatus = user.getVerificationStatus();
        user.setVerificationStatus(status);
        userRepository.save(user);

        logger.info("User {} verification status changed from {} to {}", 
                   user.getEmail(), oldStatus, status);

        // Send notification about status change
        if (status == VerificationStatus.VERIFIED) {
            notificationService.sendVerificationApprovedNotification(user);
        } else if (status == VerificationStatus.REJECTED) {
            notificationService.sendVerificationRejectedNotification(user);
        }
    }

    /**
     * Activate/deactivate user account
     */
    public void setUserActive(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        user.setIsActive(active);
        userRepository.save(user);

        logger.info("User {} account {} ", user.getEmail(), active ? "activated" : "deactivated");
    }

    /**
     * Unlock user account
     */
    public void unlockAccount(Long userId) {
        userRepository.unlockUserAccount(userId);
        logger.info("Account unlocked for user ID: {}", userId);
    }

    /**
     * Get users by verification status
     */
    @Transactional(readOnly = true)
    public Page<User> getUsersByVerificationStatus(VerificationStatus status, Pageable pageable) {
        return userRepository.findByVerificationStatus(status, pageable);
    }

    /**
     * Get users by role
     */
    @Transactional(readOnly = true)
    public Page<User> getUsersByRole(Role role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    /**
     * Search users
     */
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, pageable);
    }

    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Get users who can book (verified and active)
     */
    @Transactional(readOnly = true)
    public List<User> getUsersWhoCanBook() {
        return userRepository.findUsersWhoCanBook(LocalDateTime.now());
    }

    /**
     * Get user statistics
     */
    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics() {
        Object[] stats = userRepository.getUserStatistics(LocalDateTime.now().minusDays(30));
        
        return new UserStatistics(
            ((Number) stats[0]).longValue(), // totalUsers
            ((Number) stats[1]).longValue(), // verifiedUsers
            ((Number) stats[2]).longValue(), // activeUsers
            ((Number) stats[3]).longValue()  // newUsers (last 30 days)
        );
    }

    /**
     * Delete user account (GDPR compliance)
     */
    public void deleteUserAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Check if user has active bookings
        // This would need to be implemented with BookingService
        // For now, we'll just deactivate the account and anonymize data
        
        user.setIsActive(false);
        user.setEmail("deleted_" + userId + "@example.com");
        user.setPhone(null);
        user.setFirstName("Deleted");
        user.setLastName("User");
        
        userRepository.save(user);
        logger.info("User account anonymized for ID: {}", userId);
    }

    /**
     * Verify email
     */
    public void verifyEmail(Long userId) {
        userRepository.updateEmailVerified(userId, true);
        logger.info("Email verified for user ID: {}", userId);
    }

    /**
     * Verify phone
     */
    public void verifyPhone(Long userId) {
        userRepository.updatePhoneVerified(userId, true);
        logger.info("Phone verified for user ID: {}", userId);
    }

    /**
     * User statistics data class
     */
    public static class UserStatistics {
        private final long totalUsers;
        private final long verifiedUsers;
        private final long activeUsers;
        private final long newUsers;

        public UserStatistics(long totalUsers, long verifiedUsers, long activeUsers, long newUsers) {
            this.totalUsers = totalUsers;
            this.verifiedUsers = verifiedUsers;
            this.activeUsers = activeUsers;
            this.newUsers = newUsers;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getVerifiedUsers() { return verifiedUsers; }
        public long getActiveUsers() { return activeUsers; }
        public long getNewUsers() { return newUsers; }
    }
}
