-- Insert seed data for the bike rental application

-- Insert admin user (password is 'password' hashed with BCrypt)
INSERT INTO users (email, phone, password_hash, first_name, last_name, role, verification_status, is_active, email_verified, terms_accepted, terms_accepted_at) VALUES
('admin@bikerental.com', '+1234567890', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ROLE_ADMIN', 'VERIFIED', TRUE, TRUE, TRUE, NOW()),
('fleet@bikerental.com', '+1234567891', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Fleet', 'Manager', 'ROLE_FLEET', 'VERIFIED', TRUE, TRUE, TRUE, NOW()),
('support@bikerental.com', '+1234567892', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Support', 'Agent', 'ROLE_SUPPORT', 'VERIFIED', TRUE, TRUE, TRUE, NOW());

-- Insert verified test user
INSERT INTO users (email, phone, password_hash, first_name, last_name, role, verification_status, is_active, email_verified, terms_accepted, terms_accepted_at) VALUES
('user@example.com', '+1234567893', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'John', 'Doe', 'ROLE_USER', 'VERIFIED', TRUE, TRUE, TRUE, NOW()),
('jane@example.com', '+1234567894', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Jane', 'Smith', 'ROLE_USER', 'VERIFIED', TRUE, TRUE, TRUE, NOW());

-- Insert unverified test user
INSERT INTO users (email, phone, password_hash, first_name, last_name, role, verification_status, is_active, email_verified, terms_accepted, terms_accepted_at) VALUES
('unverified@example.com', '+1234567895', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Bob', 'Johnson', 'ROLE_USER', 'UNVERIFIED', TRUE, FALSE, TRUE, NOW());

-- Insert sample bikes
INSERT INTO bikes (model, make, year, registration_no, type, location_lat, location_lng, location_address, odometer, status, base_price_hourly, base_price_daily, base_price_monthly, description, helmet_available, helmet_price, navigation_device_available, navigation_device_price, insurance_available, insurance_price, fuel_type, engine_capacity, color, next_service_due) VALUES
('Duke 390', 'KTM', 2023, 'KTM001', 'SPORTS', 37.7749, -122.4194, 'San Francisco, CA', 1500, 'AVAILABLE', 25.00, 150.00, 3000.00, 'High-performance sports bike perfect for city rides', TRUE, 5.00, TRUE, 10.00, TRUE, 15.00, 'Petrol', 373, 'Orange', 3000),
('CBR 250R', 'Honda', 2022, 'HND001', 'SPORTS', 37.7849, -122.4094, 'San Francisco, CA', 2000, 'AVAILABLE', 20.00, 120.00, 2500.00, 'Reliable sports bike for beginners', TRUE, 5.00, FALSE, 0.00, TRUE, 12.00, 'Petrol', 249, 'Red', 4000),
('Classic 350', 'Royal Enfield', 2023, 'RE001', 'CRUISER', 37.7649, -122.4294, 'San Francisco, CA', 800, 'AVAILABLE', 18.00, 100.00, 2000.00, 'Classic cruiser with vintage charm', TRUE, 5.00, FALSE, 0.00, TRUE, 10.00, 'Petrol', 346, 'Black', 2500),
('Activa 6G', 'Honda', 2023, 'HND002', 'SCOOTER', 37.7549, -122.4394, 'San Francisco, CA', 500, 'AVAILABLE', 12.00, 70.00, 1400.00, 'Fuel-efficient scooter for city commuting', TRUE, 3.00, FALSE, 0.00, FALSE, 0.00, 'Petrol', 109, 'White', 1500),
('Ather 450X', 'Ather', 2023, 'ATH001', 'ELECTRIC', 37.7449, -122.4494, 'San Francisco, CA', 300, 'AVAILABLE', 15.00, 90.00, 1800.00, 'Electric scooter with smart features', FALSE, 0.00, TRUE, 8.00, FALSE, 0.00, 'Electric', 0, 'Blue', 10000),
('Ninja 400', 'Kawasaki', 2022, 'KAW001', 'SPORTS', 37.7349, -122.4594, 'San Francisco, CA', 1200, 'AVAILABLE', 28.00, 170.00, 3400.00, 'Powerful twin-cylinder sports bike', TRUE, 5.00, TRUE, 12.00, TRUE, 18.00, 'Petrol', 399, 'Green', 3500),
('FZ-S V3', 'Yamaha', 2023, 'YAM001', 'STANDARD', 37.7249, -122.4694, 'San Francisco, CA', 600, 'AVAILABLE', 16.00, 95.00, 1900.00, 'Stylish street fighter with LED features', TRUE, 4.00, FALSE, 0.00, TRUE, 8.00, 'Petrol', 149, 'Blue', 2000),
('Himalayan', 'Royal Enfield', 2023, 'RE002', 'TOURING', 37.7149, -122.4794, 'San Francisco, CA', 1000, 'AVAILABLE', 22.00, 130.00, 2600.00, 'Adventure touring bike for long rides', TRUE, 6.00, TRUE, 15.00, TRUE, 20.00, 'Petrol', 411, 'Granite Black', 3000),
('Dio', 'Honda', 2023, 'HND003', 'SCOOTER', 37.7049, -122.4894, 'San Francisco, CA', 200, 'AVAILABLE', 10.00, 60.00, 1200.00, 'Compact and stylish scooter', TRUE, 3.00, FALSE, 0.00, FALSE, 0.00, 'Petrol', 109, 'Yellow', 1000),
('Tata Ace', 'Tata', 2022, 'TTA001', 'DELIVERY', 37.6949, -122.4994, 'San Francisco, CA', 5000, 'AVAILABLE', 30.00, 200.00, 4000.00, 'Commercial delivery vehicle', FALSE, 0.00, TRUE, 20.00, TRUE, 25.00, 'Diesel', 694, 'White', 8000);

-- Insert sample pricing rules
INSERT INTO pricing_rules (name, description, type, is_active, priority, days_of_week, hours_of_day, multiplier, created_by) VALUES
('Weekend Surge', 'Higher pricing for weekends', 'TIME_BASED', TRUE, 10, 'SAT,SUN', '00:00-23:59', 1.3, 1),
('Peak Hours', 'Rush hour pricing', 'TIME_BASED', TRUE, 5, 'MON,TUE,WED,THU,FRI', '07:00-10:00,17:00-20:00', 1.2, 1),
('Night Discount', 'Late night discount', 'TIME_BASED', TRUE, 15, 'MON,TUE,WED,THU,FRI,SAT,SUN', '22:00-06:00', 0.9, 1),
('New User Discount', 'First booking discount for new users', 'USER_SPECIFIC', TRUE, 20, NULL, NULL, 0.8, 1),
('Long Duration Discount', 'Discount for bookings longer than 6 hours', 'DURATION_BASED', TRUE, 25, NULL, NULL, 0.85, 1);

-- Insert sample maintenance logs
INSERT INTO maintenance_logs (bike_id, maintenance_type, status, scheduled_date, description, priority, created_by) VALUES
(1, 'SCHEDULED_SERVICE', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 30 DAY), 'Regular 3000 km service', 'NORMAL', 1),
(2, 'OIL_CHANGE', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 15 DAY), 'Engine oil and filter change', 'NORMAL', 1),
(3, 'INSPECTION', 'SCHEDULED', DATE_ADD(NOW(), INTERVAL 7 DAY), 'Monthly safety inspection', 'NORMAL', 1),
(4, 'CLEANING', 'SCHEDULED', DATE_ADD(NOW(), INTERVAL 2 DAY), 'Weekly cleaning and wash', 'LOW', 1),
(5, 'SOFTWARE_UPDATE', 'SCHEDULED', DATE_ADD(NOW(), INTERVAL 5 DAY), 'Update battery management system', 'NORMAL', 1);

-- Insert sample rewards
INSERT INTO rewards (user_id, type, points, reason, status, expires_at) VALUES
(4, 'LOYALTY_POINTS', 50, 'Completed first booking', 'ACTIVE', DATE_ADD(NOW(), INTERVAL 365 DAY)),
(5, 'REFERRAL_BONUS', 100, 'Referred new user: unverified@example.com', 'ACTIVE', DATE_ADD(NOW(), INTERVAL 180 DAY)),
(4, 'MILESTONE', 75, 'Completed 5 bookings', 'ACTIVE', DATE_ADD(NOW(), INTERVAL 365 DAY)),
(5, 'DISCOUNT', 0, 'Welcome discount - 20% off', 'ACTIVE', DATE_ADD(NOW(), INTERVAL 30 DAY));

-- Update the discount reward with discount details
UPDATE rewards SET discount_percentage = 20.00, maximum_discount = 50.00, coupon_code = 'WELCOME20' WHERE id = 4;

-- Insert sample notifications
INSERT INTO notifications (user_id, type, title, message, is_read, channel) VALUES
(4, 'BOOKING_CONFIRMED', 'Booking Confirmed', 'Your bike booking has been confirmed. Booking ID: BK001', FALSE, 'email'),
(5, 'VERIFICATION_APPROVED', 'Account Verified', 'Congratulations! Your account has been verified and you can now book bikes.', FALSE, 'email'),
(6, 'VERIFICATION_PENDING', 'Documents Under Review', 'Your verification documents are under review. We will notify you once the review is complete.', FALSE, 'email'),
(4, 'REWARD_EARNED', 'Reward Earned', 'You have earned 50 loyalty points for completing your first booking!', FALSE, 'in-app'),
(5, 'PROMOTION', 'Special Offer', 'Get 20% off on your next booking with code WELCOME20. Valid for 30 days.', FALSE, 'email');

-- Insert a few sample bookings (past completed bookings)
INSERT INTO bookings (user_id, bike_id, start_time, end_time, actual_start_time, actual_end_time, type, status, total_amount, security_deposit, payment_status, handoff_complete, return_complete, start_odometer, end_odometer) VALUES
(4, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 4 HOUR, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 4 HOUR, 'HOURLY', 'COMPLETED', 100.00, 500.00, 'COMPLETED', TRUE, TRUE, 1400, 1450),
(5, 2, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 'DAILY', 'COMPLETED', 120.00, 500.00, 'COMPLETED', TRUE, TRUE, 1950, 2000),
(4, 3, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 6 HOUR, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 6 HOUR, 'HOURLY', 'COMPLETED', 108.00, 500.00, 'COMPLETED', TRUE, TRUE, 750, 800);

-- Insert corresponding payments for the completed bookings
INSERT INTO payments (booking_id, amount, currency, status, payment_type, provider, provider_reference, payment_method, net_amount) VALUES
(1, 600.00, 'USD', 'COMPLETED', 'RENTAL', 'stripe', 'pi_1234567890', 'card', 600.00),
(2, 620.00, 'USD', 'COMPLETED', 'RENTAL', 'stripe', 'pi_1234567891', 'card', 620.00),
(3, 608.00, 'USD', 'COMPLETED', 'RENTAL', 'stripe', 'pi_1234567892', 'card', 608.00);

-- Insert sample telemetry data for one of the completed bookings
INSERT INTO telemetry_data (booking_id, timestamp, latitude, longitude, speed, heading, accuracy, speed_violation, speed_limit) VALUES
(1, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 30 MINUTE, 37.7749, -122.4194, 25.5, 45, 5.0, FALSE, 50.0),
(1, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 1 HOUR, 37.7849, -122.4094, 35.2, 90, 8.0, FALSE, 60.0),
(1, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 2 HOUR, 37.7949, -122.3994, 45.8, 180, 6.0, FALSE, 50.0),
(1, DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 3 HOUR, 37.7849, -122.4094, 30.1, 270, 4.0, FALSE, 50.0);
