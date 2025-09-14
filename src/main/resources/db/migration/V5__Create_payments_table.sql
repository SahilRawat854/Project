-- Create payments table
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED', 'REFUNDED', 'PARTIALLY_REFUNDED', 'DISPUTED') NOT NULL DEFAULT 'PENDING',
    payment_type ENUM('RENTAL', 'DEPOSIT', 'EXTENSION', 'PENALTY', 'DAMAGE', 'CANCELLATION', 'ADDON', 'REFUND', 'SUBSCRIPTION', 'FLEET') NOT NULL,
    provider VARCHAR(50),
    provider_reference VARCHAR(255),
    provider_response TEXT,
    payment_method VARCHAR(50),
    card_last_four VARCHAR(4),
    card_brand VARCHAR(20),
    failure_reason VARCHAR(500),
    refund_reference VARCHAR(255),
    refunded_amount DECIMAL(10,2) DEFAULT 0.00,
    fee_amount DECIMAL(10,2) DEFAULT 0.00,
    net_amount DECIMAL(10,2),
    description VARCHAR(500),
    customer_email VARCHAR(255),
    billing_address TEXT,
    metadata TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT chk_refunded_amount CHECK (refunded_amount >= 0)
);

-- Create indexes for payments table
CREATE INDEX idx_booking_id ON payments(booking_id);
CREATE INDEX idx_status ON payments(status);
CREATE INDEX idx_provider_reference ON payments(provider_reference);
CREATE INDEX idx_payment_type ON payments(payment_type);
CREATE INDEX idx_provider ON payments(provider);
CREATE INDEX idx_created_at ON payments(created_at);
