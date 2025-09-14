-- Create disputes table
CREATE TABLE disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    issue_text TEXT NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'ESCALATED', 'RESOLVED', 'CLOSED', 'CANCELLED') NOT NULL DEFAULT 'OPEN',
    category VARCHAR(50),
    priority VARCHAR(20),
    resolution_text TEXT,
    resolved_by BIGINT NULL,
    resolved_at TIMESTAMP NULL,
    escalated_at TIMESTAMP NULL,
    escalated_to BIGINT NULL,
    refund_amount DECIMAL(10,2) DEFAULT 0.00,
    compensation_amount DECIMAL(10,2) DEFAULT 0.00,
    penalty_waived DECIMAL(10,2) DEFAULT 0.00,
    evidence_photos TEXT,
    admin_notes TEXT,
    customer_satisfaction_rating INT,
    follow_up_required BOOLEAN DEFAULT FALSE,
    follow_up_date TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (escalated_to) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_satisfaction_rating CHECK (customer_satisfaction_rating IS NULL OR (customer_satisfaction_rating >= 1 AND customer_satisfaction_rating <= 5)),
    CONSTRAINT chk_dispute_amounts CHECK (refund_amount >= 0 AND compensation_amount >= 0 AND penalty_waived >= 0)
);

-- Create indexes for disputes table
CREATE INDEX idx_booking_id ON disputes(booking_id);
CREATE INDEX idx_user_id ON disputes(user_id);
CREATE INDEX idx_status ON disputes(status);
CREATE INDEX idx_created_at ON disputes(created_at);
CREATE INDEX idx_category ON disputes(category);
CREATE INDEX idx_priority ON disputes(priority);
CREATE INDEX idx_resolved_by ON disputes(resolved_by);
CREATE INDEX idx_escalated_to ON disputes(escalated_to);
