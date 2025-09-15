package com.bikerental.service;

import com.bikerental.model.Document;
import com.bikerental.model.User;
import com.bikerental.model.enums.DocumentStatus;
import com.bikerental.model.enums.DocumentType;
import com.bikerental.repository.DocumentRepository;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service class for Document entity operations.
 * Handles file uploads, document verification, and document management.
 */
@Service
@Transactional
public class DocumentService {
    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);
    
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "pdf");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    @Value("${app.upload.directory}")
    private String uploadDirectory;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    /**
     * Upload a document for a user
     */
    public Document uploadDocument(Long userId, DocumentType type, MultipartFile file) {
        logger.info("Uploading document of type {} for user {}", type, userId);

        // Validate file
        validateFile(file);

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Create upload directory if it doesn't exist
        try {
            Path uploadPath = Paths.get(uploadDirectory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String filename = UUID.randomUUID().toString() + "." + extension;
            Path filePath = uploadPath.resolve(filename);

            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Create document entity
            Document document = new Document();
            document.setUser(user);
            document.setType(type);
            document.setFilePath(filePath.toString());
            document.setOriginalFilename(originalFilename);
            document.setFileSize(file.getSize());
            document.setContentType(file.getContentType());
            document.setStatus(DocumentStatus.PENDING);

            Document savedDocument = documentRepository.save(document);
            logger.info("Document uploaded successfully with ID: {}", savedDocument.getId());

            // Check if user now has all required documents
            checkUserVerificationEligibility(userId);

            return savedDocument;

        } catch (IOException e) {
            logger.error("Error uploading file: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("File size exceeds maximum limit of 10MB");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            throw new RuntimeException("Invalid filename");
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("File type not allowed. Allowed types: " + ALLOWED_EXTENSIONS);
        }
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }

    /**
     * Approve a document
     */
    public void approveDocument(Long documentId, Long approvedBy) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));

        User approver = userRepository.findById(approvedBy)
                .orElseThrow(() -> new RuntimeException("Approver not found: " + approvedBy));

        document.setStatus(DocumentStatus.APPROVED);
        document.setApprovedBy(approver);
        document.setApprovedAt(LocalDateTime.now());

        documentRepository.save(document);
        logger.info("Document {} approved by {}", documentId, approver.getEmail());

        // Check if user is now fully verified
        checkUserVerificationEligibility(document.getUser().getId());
    }

    /**
     * Reject a document
     */
    public void rejectDocument(Long documentId, String rejectionReason, Long rejectedBy) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));

        User rejector = userRepository.findById(rejectedBy)
                .orElseThrow(() -> new RuntimeException("Rejector not found: " + rejectedBy));

        document.setStatus(DocumentStatus.REJECTED);
        document.setRejectionReason(rejectionReason);
        document.setApprovedBy(rejector);
        document.setApprovedAt(LocalDateTime.now());

        documentRepository.save(document);
        logger.info("Document {} rejected by {} with reason: {}", 
                   documentId, rejector.getEmail(), rejectionReason);

        // Update user verification status if needed
        checkUserVerificationEligibility(document.getUser().getId());
    }

    /**
     * Check if user has all required documents approved and update verification status
     */
    private void checkUserVerificationEligibility(Long userId) {
        long approvedRequiredDocs = documentRepository.countRequiredApprovedDocumentsByUser(userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        if (approvedRequiredDocs >= 3) { // All 3 required documents approved
            if (user.getVerificationStatus() != com.bikerental.model.enums.VerificationStatus.VERIFIED) {
                userService.updateVerificationStatus(userId, 
                    com.bikerental.model.enums.VerificationStatus.VERIFIED);
            }
        } else if (approvedRequiredDocs > 0) {
            if (user.getVerificationStatus() == com.bikerental.model.enums.VerificationStatus.UNVERIFIED) {
                userService.updateVerificationStatus(userId, 
                    com.bikerental.model.enums.VerificationStatus.PENDING);
            }
        }
    }

    /**
     * Get documents by user
     */
    @Transactional(readOnly = true)
    public List<Document> getUserDocuments(Long userId) {
        return documentRepository.findByUserId(userId);
    }

    /**
     * Get documents by user and type
     */
    @Transactional(readOnly = true)
    public List<Document> getUserDocumentsByType(Long userId, DocumentType type) {
        return documentRepository.findByUserIdAndType(userId, type);
    }

    /**
     * Get pending documents for admin approval
     */
    @Transactional(readOnly = true)
    public List<Document> getPendingDocuments() {
        return documentRepository.findPendingDocuments();
    }

    /**
     * Get documents by status
     */
    @Transactional(readOnly = true)
    public Page<Document> getDocumentsByStatus(DocumentStatus status, Pageable pageable) {
        return documentRepository.findByStatus(status, pageable);
    }

    /**
     * Get all documents
     */
    @Transactional(readOnly = true)
    public Page<Document> getAllDocuments(Pageable pageable) {
        return documentRepository.findAll(pageable);
    }

    /**
     * Delete a document
     */
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));

        // Delete physical file
        try {
            Path filePath = Paths.get(document.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            logger.error("Error deleting file: {}", e.getMessage());
        }

        // Delete from database
        documentRepository.delete(document);
        logger.info("Document {} deleted", documentId);

        // Recheck user verification status
        checkUserVerificationEligibility(document.getUser().getId());
    }

    /**
     * Get expired documents
     */
    @Transactional(readOnly = true)
    public List<Document> getExpiredDocuments() {
        return documentRepository.findExpiredDocuments(LocalDateTime.now());
    }

    /**
     * Get documents expiring soon
     */
    @Transactional(readOnly = true)
    public List<Document> getDocumentsExpiringSoon(int daysAhead) {
        LocalDateTime threshold = LocalDateTime.now().plusDays(daysAhead);
        return documentRepository.findDocumentsExpiringSoon(LocalDateTime.now(), threshold);
    }

    /**
     * Get stale pending documents
     */
    @Transactional(readOnly = true)
    public List<Document> getStalePendingDocuments(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        return documentRepository.findStalePendingDocuments(cutoffDate);
    }

    /**
     * Check if user has uploaded a specific document type
     */
    @Transactional(readOnly = true)
    public boolean hasUserUploadedDocument(Long userId, DocumentType type) {
        List<Document> documents = documentRepository.findByUserIdAndType(userId, type);
        return !documents.isEmpty();
    }

    /**
     * Check if user has all required documents approved
     */
    @Transactional(readOnly = true)
    public boolean hasUserAllRequiredDocuments(Long userId) {
        long approvedCount = documentRepository.countRequiredApprovedDocumentsByUser(userId);
        return approvedCount >= 3;
    }

    /**
     * Get document by ID (with access control)
     */
    @Transactional(readOnly = true)
    public Document getDocument(Long documentId, Long requestingUserId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));

        // Check if user has access to this document
        User requestingUser = userRepository.findById(requestingUserId)
                .orElseThrow(() -> new RuntimeException("User not found: " + requestingUserId));

        // User can access their own documents, or admin/support can access any
        if (!document.getUser().getId().equals(requestingUserId) && 
            !requestingUser.getRole().canProvideSupport()) {
            throw new RuntimeException("Access denied to document: " + documentId);
        }

        return document;
    }
}
