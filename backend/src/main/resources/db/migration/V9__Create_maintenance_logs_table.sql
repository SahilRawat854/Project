-- Create maintenance_logs table
CREATE TABLE maintenance_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bike_id BIGINT NOT NULL,
    maintenance_type ENUM(
        'SCHEDULED_SERVICE', 'EMERGENCY_REPAIR', 'OIL_CHANGE', 'TIRE_REPLACEMENT', 'BRAKE_SERVICE',
        'ENGINE_REPAIR', 'ELECTRICAL_REPAIR', 'BODY_WORK', 'BATTERY_REPLACEMENT', 'CHAIN_SPROCKET',
        'INSPECTION', 'CLEANING', 'SOFTWARE_UPDATE', 'RECALL_SERVICE', 'ACCIDENT_REPAIR', 'OTHER'
    ) NOT NULL,
    status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'ON_HOLD', 'OVERDUE') NOT NULL DEFAULT 'SCHEDULED',
    scheduled_date TIMESTAMP NOT NULL,
    completed_date TIMESTAMP NULL,
    kms_at_service INT,
    description TEXT,
    work_performed TEXT,
    parts_replaced TEXT,
    cost DECIMAL(10,2) DEFAULT 0.00,
    service_provider VARCHAR(255),
    technician_name VARCHAR(255),
    service_center_location VARCHAR(255),
    notes TEXT,
    next_service_due_kms INT,
    next_service_due_date TIMESTAMP NULL,
    warranty_valid_until TIMESTAMP NULL,
    invoice_number VARCHAR(100),
    invoice_photos TEXT,
    before_service_photos TEXT,
    after_service_photos TEXT,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    estimated_completion_time INT,
    actual_completion_time INT,
    created_by BIGINT NULL,
    completed_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 0,
    
    FOREIGN KEY (bike_id) REFERENCES bikes(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (completed_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_cost CHECK (cost >= 0),
    CONSTRAINT chk_completion_times CHECK (estimated_completion_time IS NULL OR estimated_completion_time > 0)
);

-- Create indexes for maintenance_logs table
CREATE INDEX idx_bike_id ON maintenance_logs(bike_id);
CREATE INDEX idx_status ON maintenance_logs(status);
CREATE INDEX idx_scheduled_date ON maintenance_logs(scheduled_date);
CREATE INDEX idx_maintenance_type ON maintenance_logs(maintenance_type);
CREATE INDEX idx_priority ON maintenance_logs(priority);
CREATE INDEX idx_created_by ON maintenance_logs(created_by);
CREATE INDEX idx_completed_by ON maintenance_logs(completed_by);
