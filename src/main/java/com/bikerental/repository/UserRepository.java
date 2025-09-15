package com.bikerental.repository;

import com.bikerental.model.User;
import com.bikerental.model.enums.Role;
import com.bikerental.model.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * Provides custom queries for user management and authentication.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    /**
     * Find user by email address
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by phone number
     */
    Optional<User> findByPhone(String phone);

    /**
     * Find user by email or phone
     */
    @Query("SELECT u FROM User u WHERE u.email = :emailOrPhone OR u.phone = :emailOrPhone")
    Optional<User> findByEmailOrPhone(@Param("emailOrPhone") String emailOrPhone);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if phone exists
     */
    boolean existsByPhone(String phone);

    /**
     * Find users by verification status
     */
    Page<User> findByVerificationStatus(VerificationStatus status, Pageable pageable);

    /**
     * Find users by role
     */
    Page<User> findByRole(Role role, Pageable pageable);

    /**
     * Find active users
     */
    Page<User> findByIsActiveTrue(Pageable pageable);

    /**
     * Find inactive users
     */
    Page<User> findByIsActiveFalse(Pageable pageable);

    /**
     * Find users with account locked
     */
    @Query("SELECT u FROM User u WHERE u.accountLockedUntil IS NOT NULL AND u.accountLockedUntil > :now")
    List<User> findLockedUsers(@Param("now") LocalDateTime now);

    /**
     * Find users who haven't logged in for a specified period
     */
    @Query("SELECT u FROM User u WHERE u.lastLogin < :cutoffDate OR u.lastLogin IS NULL")
    List<User> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find users by verification status and role
     */
    @Query("SELECT u FROM User u WHERE u.verificationStatus = :status AND u.role = :role")
    Page<User> findByVerificationStatusAndRole(
        @Param("status") VerificationStatus status, 
        @Param("role") Role role, 
        Pageable pageable
    );

    /**
     * Find users created within a date range
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findUsersCreatedBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Count users by verification status
     */
    long countByVerificationStatus(VerificationStatus status);

    /**
     * Count users by role
     */
    long countByRole(Role role);

    /**
     * Count active users
     */
    long countByIsActiveTrue();

    /**
     * Update user's last login time
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLogin = :loginTime WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * Update user's failed login attempts
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = :attempts WHERE u.id = :userId")
    void updateFailedLoginAttempts(@Param("userId") Long userId, @Param("attempts") Integer attempts);

    /**
     * Lock user account until specified time
     */
    @Modifying
    @Query("UPDATE User u SET u.accountLockedUntil = :lockUntil WHERE u.id = :userId")
    void lockUserAccount(@Param("userId") Long userId, @Param("lockUntil") LocalDateTime lockUntil);

    /**
     * Unlock user account
     */
    @Modifying
    @Query("UPDATE User u SET u.accountLockedUntil = NULL, u.failedLoginAttempts = 0 WHERE u.id = :userId")
    void unlockUserAccount(@Param("userId") Long userId);

    /**
     * Update user verification status
     */
    @Modifying
    @Query("UPDATE User u SET u.verificationStatus = :status WHERE u.id = :userId")
    void updateVerificationStatus(@Param("userId") Long userId, @Param("status") VerificationStatus status);

    /**
     * Update user email verification status
     */
    @Modifying
    @Query("UPDATE User u SET u.emailVerified = :verified WHERE u.id = :userId")
    void updateEmailVerified(@Param("userId") Long userId, @Param("verified") Boolean verified);

    /**
     * Update user phone verification status
     */
    @Modifying
    @Query("UPDATE User u SET u.phoneVerified = :verified WHERE u.id = :userId")
    void updatePhoneVerified(@Param("userId") Long userId, @Param("verified") Boolean verified);

    /**
     * Find users with unread notifications
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.notifications n WHERE n.isRead = false")
    List<User> findUsersWithUnreadNotifications();

    /**
     * Search users by name or email
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find users who can book (verified and active)
     */
    @Query("SELECT u FROM User u WHERE u.verificationStatus = 'VERIFIED' AND u.isActive = true AND " +
           "(u.accountLockedUntil IS NULL OR u.accountLockedUntil <= :now)")
    List<User> findUsersWhoCanBook(@Param("now") LocalDateTime now);

    /**
     * Get user statistics
     */
    @Query("SELECT " +
           "COUNT(u) as totalUsers, " +
           "SUM(CASE WHEN u.verificationStatus = 'VERIFIED' THEN 1 ELSE 0 END) as verifiedUsers, " +
           "SUM(CASE WHEN u.isActive = true THEN 1 ELSE 0 END) as activeUsers, " +
           "SUM(CASE WHEN u.createdAt >= :startDate THEN 1 ELSE 0 END) as newUsers " +
           "FROM User u")
    Object[] getUserStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Count users created after date
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate")
    long countUsersCreatedAfter(@Param("startDate") LocalDateTime startDate);

    /**
     * Find recent users
     */
    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    List<User> findRecentUsers(Pageable pageable);

    /**
     * Find pending verifications
     */
    @Query("SELECT u FROM User u WHERE u.verificationStatus = 'PENDING' ORDER BY u.createdAt DESC")
    List<User> findPendingVerifications(Pageable pageable);
}
