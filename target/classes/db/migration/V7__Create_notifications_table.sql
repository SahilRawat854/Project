-- Create notifications table
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type ENUM(
        'BOOKING_CONFIRMED', 'BOOKING_CANCELLED', 'BOOKING_REMINDER', 'BOOKING_STARTED', 'BOOKING_COMPLETED',
        'PAYMENT_SUCCESS', 'PAYMENT_FAILED', 'PAYMENT_REFUND',
        'VERIFICATION_APPROVED', 'VERIFICATION_REJECTED', 'VERIFICATION_PENDING',
        'BIKE_NEAR_PICKUP', 'BIKE_SERVICE_DUE', 'BIKE_AVAILABLE',
        'DELIVERY_ASSIGNED', 'DELIVERY_PICKED_UP', 'DELIVERY_IN_TRANSIT', 'DELIVERY_DELIVERED', 'DELIVERY_FAILED',
        'SPEED_VIOLATION', 'PENALTY_APPLIED',
        'SYSTEM_MAINTENANCE', 'ACCOUNT_LOCKED', 'PASSWORD_RESET',
        'REWARD_EARNED', 'PROMOTION',
        'GENERAL', 'SECURITY_ALERT'
    ) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    payload TEXT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    is_sent BOOLEAN NOT NULL DEFAULT FALSE,
    channel VARCHAR(50),
    reference_id VARCHAR(100),
    action_url VARCHAR(500),
    expires_at TIMESTAMP NULL,
    sent_at TIMESTAMP NULL,
    read_at TIMESTAMP NULL,
    delivery_status VARCHAR(50),
    error_message VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for notifications table
CREATE INDEX idx_user_id ON notifications(user_id);
CREATE INDEX idx_type ON notifications(type);
CREATE INDEX idx_read ON notifications(is_read);
CREATE INDEX idx_sent ON notifications(is_sent);
CREATE INDEX idx_created_at ON notifications(created_at);
CREATE INDEX idx_reference_id ON notifications(reference_id);
CREATE INDEX idx_expires_at ON notifications(expires_at);
