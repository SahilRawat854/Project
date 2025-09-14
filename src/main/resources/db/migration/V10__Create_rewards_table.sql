-- Create rewards table
CREATE TABLE rewards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type ENUM(
        'LOYALTY_POINTS', 'REFERRAL_BONUS', 'MILESTONE', 'DISCOUNT', 'CASHBACK', 'PROMOTIONAL',
        'COMPENSATION', 'GIFT', 'SEASONAL', 'SERVICE_RECOVERY', 'EARLY_ADOPTER', 'CONTEST_PRIZE'
    ) NOT NULL,
    points INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status ENUM('ACTIVE', 'USED', 'EXPIRED', 'CANCELLED', 'ON_HOLD') NOT NULL DEFAULT 'ACTIVE',
    cash_value DECIMAL(10,2),
    discount_percentage DECIMAL(5,2),
    discount_amount DECIMAL(10,2),
    expires_at TIMESTAMP NULL,
    used_at TIMESTAMP NULL,
    reference_id VARCHAR(100),
    reference_type VARCHAR(50),
    coupon_code VARCHAR(50),
    minimum_order_value DECIMAL(10,2),
    maximum_discount DECIMAL(10,2),
    usage_count INT DEFAULT 0,
    max_usage_count INT DEFAULT 1,
    description TEXT,
    issued_by BIGINT NULL,
    used_in_booking BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (issued_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (used_in_booking) REFERENCES bookings(id) ON DELETE SET NULL,
    CONSTRAINT chk_points CHECK (points >= 0),
    CONSTRAINT chk_discount_percentage CHECK (discount_percentage IS NULL OR (discount_percentage >= 0 AND discount_percentage <= 100)),
    CONSTRAINT chk_reward_amounts CHECK (cash_value IS NULL OR cash_value >= 0),
    CONSTRAINT chk_usage_count CHECK (usage_count >= 0 AND usage_count <= max_usage_count)
);

-- Create indexes for rewards table
CREATE INDEX idx_user_id ON rewards(user_id);
CREATE INDEX idx_type ON rewards(type);
CREATE INDEX idx_status ON rewards(status);
CREATE INDEX idx_expires_at ON rewards(expires_at);
CREATE INDEX idx_coupon_code ON rewards(coupon_code);
CREATE INDEX idx_reference_id ON rewards(reference_id);
CREATE INDEX idx_issued_by ON rewards(issued_by);
