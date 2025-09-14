-- Create pricing_rules table
CREATE TABLE pricing_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    type ENUM(
        'BASE', 'TIME_BASED', 'LOCATION_BASED', 'SURGE', 'SEASONAL', 'PROMOTIONAL',
        'USER_SPECIFIC', 'BIKE_TYPE', 'DURATION_BASED', 'DYNAMIC', 'CORPORATE',
        'EARLY_BIRD', 'LAST_MINUTE', 'WEATHER_BASED'
    ) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    priority INT NOT NULL DEFAULT 1,
    start_time TIMESTAMP NULL,
    end_time TIMESTAMP NULL,
    days_of_week VARCHAR(50),
    hours_of_day VARCHAR(100),
    applicable_locations TEXT,
    location_radius DECIMAL(8,2),
    applicable_bike_types VARCHAR(255),
    applicable_bike_ids TEXT,
    applicable_user_roles VARCHAR(100),
    new_user_only BOOLEAN DEFAULT FALSE,
    minimum_bookings INT,
    minimum_duration_hours INT,
    maximum_duration_hours INT,
    minimum_amount DECIMAL(10,2),
    booking_types VARCHAR(100),
    multiplier DECIMAL(5,2),
    fixed_discount DECIMAL(10,2),
    percentage_discount DECIMAL(5,2),
    maximum_discount DECIMAL(10,2),
    surge_threshold INT,
    demand_multiplier DECIMAL(5,2),
    parameters TEXT,
    conditions TEXT,
    created_by BIGINT NULL,
    usage_count INT DEFAULT 0,
    last_used_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_priority CHECK (priority > 0),
    CONSTRAINT chk_multiplier CHECK (multiplier IS NULL OR multiplier > 0),
    CONSTRAINT chk_percentage_discount CHECK (percentage_discount IS NULL OR (percentage_discount >= 0 AND percentage_discount <= 100)),
    CONSTRAINT chk_pricing_amounts CHECK (fixed_discount IS NULL OR fixed_discount >= 0)
);

-- Create indexes for pricing_rules table
CREATE INDEX idx_name ON pricing_rules(name);
CREATE INDEX idx_type ON pricing_rules(type);
CREATE INDEX idx_active ON pricing_rules(is_active);
CREATE INDEX idx_priority ON pricing_rules(priority);
CREATE INDEX idx_created_by ON pricing_rules(created_by);
CREATE INDEX idx_start_time ON pricing_rules(start_time);
CREATE INDEX idx_end_time ON pricing_rules(end_time);
