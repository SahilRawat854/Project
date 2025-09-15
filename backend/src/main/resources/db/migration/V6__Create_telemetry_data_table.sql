-- Create telemetry_data table
CREATE TABLE telemetry_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    latitude DECIMAL(10,8) NOT NULL,
    longitude DECIMAL(11,8) NOT NULL,
    speed DECIMAL(5,2),
    heading INT,
    altitude DECIMAL(8,2),
    accuracy DECIMAL(5,2),
    battery_level INT,
    fuel_level INT,
    engine_temperature INT,
    odometer_reading INT,
    speed_violation BOOLEAN DEFAULT FALSE,
    speed_limit DECIMAL(5,2),
    location_name VARCHAR(255),
    device_id VARCHAR(100),
    signal_strength INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT chk_coordinates CHECK (latitude >= -90 AND latitude <= 90 AND longitude >= -180 AND longitude <= 180),
    CONSTRAINT chk_speed CHECK (speed IS NULL OR speed >= 0),
    CONSTRAINT chk_heading CHECK (heading IS NULL OR (heading >= 0 AND heading <= 360)),
    CONSTRAINT chk_battery_level CHECK (battery_level IS NULL OR (battery_level >= 0 AND battery_level <= 100)),
    CONSTRAINT chk_fuel_level CHECK (fuel_level IS NULL OR (fuel_level >= 0 AND fuel_level <= 100))
);

-- Create indexes for telemetry_data table
CREATE INDEX idx_booking_id ON telemetry_data(booking_id);
CREATE INDEX idx_timestamp ON telemetry_data(timestamp);
CREATE INDEX idx_speed_violation ON telemetry_data(speed_violation);
CREATE INDEX idx_device_id ON telemetry_data(device_id);
CREATE INDEX idx_coordinates ON telemetry_data(latitude, longitude);
