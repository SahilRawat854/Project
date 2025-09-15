package com.bikerental.repository;

import com.bikerental.model.Document;
import com.bikerental.model.enums.DocumentStatus;
import com.bikerental.model.enums.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Document entity operations.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /**
     * Find documents by user
     */
    List<Document> findByUserId(Long userId);

    /**
     * Find documents by user and type
     */
    List<Document> findByUserIdAndType(Long userId, DocumentType type);

    /**
     * Find documents by status
     */
    Page<Document> findByStatus(DocumentStatus status, Pageable pageable);

    /**
     * Find documents by type
     */
    Page<Document> findByType(DocumentType type, Pageable pageable);

    /**
     * Find pending documents for approval
     */
    @Query("SELECT d FROM Document d WHERE d.status = 'PENDING' ORDER BY d.createdAt ASC")
    List<Document> findPendingDocuments();

    /**
     * Find approved documents by user
     */
    @Query("SELECT d FROM Document d WHERE d.user.id = :userId AND d.status = 'APPROVED'")
    List<Document> findApprovedDocumentsByUser(@Param("userId") Long userId);

    /**
     * Find expired documents
     */
    @Query("SELECT d FROM Document d WHERE d.expiryDate IS NOT NULL AND d.expiryDate < :now")
    List<Document> findExpiredDocuments(@Param("now") LocalDateTime now);

    /**
     * Find documents expiring soon
     */
    @Query("SELECT d FROM Document d WHERE d.expiryDate IS NOT NULL " +
           "AND d.expiryDate BETWEEN :now AND :expiryThreshold")
    List<Document> findDocumentsExpiringSoon(
        @Param("now") LocalDateTime now,
        @Param("expiryThreshold") LocalDateTime expiryThreshold
    );

    /**
     * Check if user has all required documents approved
     */
    @Query("SELECT COUNT(DISTINCT d.type) FROM Document d WHERE d.user.id = :userId " +
           "AND d.status = 'APPROVED' AND d.type IN ('DRIVING_LICENSE', 'AGE_PROOF', 'ADDRESS_PROOF')")
    long countRequiredApprovedDocumentsByUser(@Param("userId") Long userId);

    /**
     * Find documents by approved by admin
     */
    List<Document> findByApprovedById(Long adminId);

    /**
     * Find documents pending approval for more than specified days
     */
    @Query("SELECT d FROM Document d WHERE d.status = 'PENDING' " +
           "AND d.createdAt < :cutoffDate")
    List<Document> findStalePendingDocuments(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Count documents by status
     */
    long countByStatus(DocumentStatus status);

    /**
     * Count documents by type
     */
    long countByType(DocumentType type);

    /**
     * Find documents by user and status
     */
    List<Document> findByUserIdAndStatus(Long userId, DocumentStatus status);
}
