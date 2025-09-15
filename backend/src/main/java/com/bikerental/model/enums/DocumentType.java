package com.bikerental.model.enums;

/**
 * Types of documents required for user verification.
 */
public enum DocumentType {
    /**
     * Driving license - required for bike rental
     */
    DRIVING_LICENSE("Driving License"),
    
    /**
     * Age proof document (passport, birth certificate, etc.)
     */
    AGE_PROOF("Age Proof"),
    
    /**
     * Address proof document (utility bill, bank statement, etc.)
     */
    ADDRESS_PROOF("Address Proof"),
    
    /**
     * Identity proof (Aadhaar, passport, etc.)
     */
    IDENTITY_PROOF("Identity Proof"),
    
    /**
     * Additional documents for special cases
     */
    OTHER("Other");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this document type is required for basic verification
     */
    public boolean isRequired() {
        return this == DRIVING_LICENSE || this == AGE_PROOF || this == ADDRESS_PROOF;
    }

    /**
     * Get the maximum file size allowed for this document type (in bytes)
     */
    public long getMaxFileSize() {
        return 10 * 1024 * 1024; // 10MB for all document types
    }

    /**
     * Get allowed file extensions for this document type
     */
    public String[] getAllowedExtensions() {
        return new String[]{"jpg", "jpeg", "png", "pdf"};
    }
}
