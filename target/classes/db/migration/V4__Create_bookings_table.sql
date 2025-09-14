-- Create bookings table
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    bike_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    actual_start_time TIMESTAMP NULL,
    actual_end_time TIMESTAMP NULL,
    type ENUM('HOURLY', 'DAILY', 'MONTHLY', 'SUBSCRIPTION', 'BULK', 'DELIVERY') NOT NULL DEFAULT 'HOURLY',
    status ENUM('PENDING', 'CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED', 'NO_SHOW', 'EXPIRED') NOT NULL DEFAULT 'PENDING',
    pickup_location VARCHAR(500),
    pickup_lat DECIMAL(10,8),
    pickup_lng DECIMAL(11,8),
    dropoff_location VARCHAR(500),
    dropoff_lat DECIMAL(10,8),
    dropoff_lng DECIMAL(11,8),
    price_breakdown TEXT,
    total_amount DECIMAL(10,2) NOT NULL,
    security_deposit DECIMAL(10,2) NOT NULL,
    payment_status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED', 'REFUNDED', 'PARTIALLY_REFUNDED', 'DISPUTED') NOT NULL DEFAULT 'PENDING',
    extras TEXT,
    helmet_included BOOLEAN DEFAULT FALSE,
    navigation_device_included BOOLEAN DEFAULT FALSE,
    insurance_included BOOLEAN DEFAULT FALSE,
    subscription_id VARCHAR(100),
    auto_renew BOOLEAN DEFAULT FALSE,
    handoff_complete BOOLEAN DEFAULT FALSE,
    handoff_by VARCHAR(255),
    handoff_notes TEXT,
    return_complete BOOLEAN DEFAULT FALSE,
    return_by VARCHAR(255),
    return_notes TEXT,
    return_photos TEXT,
    damage_reported BOOLEAN DEFAULT FALSE,
    damage_cost DECIMAL(10,2) DEFAULT 0.00,
    start_odometer INT,
    end_odometer INT,
    speed_violations INT DEFAULT 0,
    penalty_amount DECIMAL(10,2) DEFAULT 0.00,
    is_delivery BOOLEAN DEFAULT FALSE,
    delivery_notes TEXT,
    proof_of_delivery VARCHAR(500),
    recipient_otp VARCHAR(10),
    delivery_window_start TIMESTAMP NULL,
    delivery_window_end TIMESTAMP NULL,
    original_end_time TIMESTAMP NULL,
    extension_count INT DEFAULT 0,
    extension_amount DECIMAL(10,2) DEFAULT 0.00,
    cancellation_reason VARCHAR(500),
    cancellation_fee DECIMAL(10,2) DEFAULT 0.00,
    refund_amount DECIMAL(10,2) DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (bike_id) REFERENCES bikes(id) ON DELETE CASCADE,
    CONSTRAINT chk_booking_times CHECK (end_time > start_time),
    CONSTRAINT chk_booking_amounts CHECK (total_amount >= 0 AND security_deposit >= 0)
);

-- Create indexes for bookings table
CREATE INDEX idx_user_id ON bookings(user_id);
CREATE INDEX idx_bike_id ON bookings(bike_id);
CREATE INDEX idx_status ON bookings(status);
CREATE INDEX idx_start_time ON bookings(start_time);
CREATE INDEX idx_end_time ON bookings(end_time);
CREATE INDEX idx_payment_status ON bookings(payment_status);
CREATE INDEX idx_type ON bookings(type);
CREATE INDEX idx_subscription_id ON bookings(subscription_id);
