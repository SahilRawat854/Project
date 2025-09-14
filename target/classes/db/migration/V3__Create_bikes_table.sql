-- Create bikes table
CREATE TABLE bikes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NULL, -- NULL for company-owned bikes
    model VARCHAR(255) NOT NULL,
    make VARCHAR(255) NOT NULL,
    year INT NOT NULL,
    registration_no VARCHAR(20) NOT NULL UNIQUE,
    type ENUM('STANDARD', 'SPORTS', 'CRUISER', 'TOURING', 'SCOOTER', 'ELECTRIC', 'DELIVERY') NOT NULL DEFAULT 'STANDARD',
    location_lat DECIMAL(10,8) NOT NULL,
    location_lng DECIMAL(11,8) NOT NULL,
    location_address VARCHAR(500),
    odometer INT NOT NULL DEFAULT 0,
    status ENUM('AVAILABLE', 'RENTED', 'MAINTENANCE', 'RESERVED', 'OUT_OF_SERVICE') NOT NULL DEFAULT 'AVAILABLE',
    base_price_hourly DECIMAL(10,2) NOT NULL,
    base_price_daily DECIMAL(10,2) NOT NULL,
    base_price_monthly DECIMAL(10,2) NOT NULL,
    description TEXT,
    features TEXT,
    helmet_available BOOLEAN DEFAULT FALSE,
    helmet_price DECIMAL(10,2) DEFAULT 0.00,
    navigation_device_available BOOLEAN DEFAULT FALSE,
    navigation_device_price DECIMAL(10,2) DEFAULT 0.00,
    insurance_available BOOLEAN DEFAULT FALSE,
    insurance_price DECIMAL(10,2) DEFAULT 0.00,
    fuel_type VARCHAR(50),
    engine_capacity INT,
    color VARCHAR(50),
    is_peer_to_peer BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    last_service_odometer INT DEFAULT 0,
    next_service_due INT,
    image_paths TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_year CHECK (year >= 1900 AND year <= 2030),
    CONSTRAINT chk_location_lat CHECK (location_lat >= -90 AND location_lat <= 90),
    CONSTRAINT chk_location_lng CHECK (location_lng >= -180 AND location_lng <= 180),
    CONSTRAINT chk_odometer CHECK (odometer >= 0),
    CONSTRAINT chk_prices CHECK (base_price_hourly > 0 AND base_price_daily > 0 AND base_price_monthly > 0)
);

-- Create indexes for bikes table
CREATE INDEX idx_owner_id ON bikes(owner_id);
CREATE INDEX idx_status ON bikes(status);
CREATE INDEX idx_location ON bikes(location_lat, location_lng);
CREATE INDEX idx_registration_no ON bikes(registration_no);
CREATE INDEX idx_type ON bikes(type);
CREATE INDEX idx_is_active ON bikes(is_active);
CREATE INDEX idx_next_service_due ON bikes(next_service_due);
