CREATE DATABASE IF NOT EXISTS food_donation_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE food_donation_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reports;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS pickup_requests;
DROP TABLE IF EXISTS food_donations;
DROP TABLE IF EXISTS donors;
DROP TABLE IF EXISTS ngos;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    organization_name VARCHAR(160) NOT NULL,
    contact_person VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    address TEXT NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('DONOR', 'NGO', 'ADMIN') NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_role (role),
    INDEX idx_users_approval (approved, active)
);

CREATE TABLE donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    donor_type VARCHAR(80) NOT NULL,
    license_number VARCHAR(100) NOT NULL,
    rating DECIMAL(3,2) NOT NULL DEFAULT 5.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_donors_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE ngos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    registration_number VARCHAR(100) NOT NULL,
    service_area VARCHAR(180) NOT NULL,
    capacity_per_day INT NOT NULL DEFAULT 0,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ngos_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    designation VARCHAR(100) NOT NULL DEFAULT 'System Administrator',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_admin_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE food_donations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    food_name VARCHAR(140) NOT NULL,
    quantity VARCHAR(80) NOT NULL,
    quantity_value DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    food_type VARCHAR(80) NOT NULL,
    preparation_date DATETIME NOT NULL,
    expiry_date DATETIME NOT NULL,
    pickup_address TEXT NOT NULL,
    handling_instructions TEXT,
    image_path VARCHAR(500),
    status ENUM('AVAILABLE', 'ACCEPTED', 'PICKED_UP', 'DELIVERED', 'COMPLETED', 'EXPIRED', 'CANCELLED')
        NOT NULL DEFAULT 'AVAILABLE',
    accepted_by_ngo_id INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_food_donations_donor
        FOREIGN KEY (donor_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_food_donations_ngo
        FOREIGN KEY (accepted_by_ngo_id) REFERENCES users(id)
        ON DELETE SET NULL,
    INDEX idx_food_status_expiry (status, expiry_date),
    INDEX idx_food_type (food_type),
    INDEX idx_food_quantity (quantity_value)
);

CREATE TABLE pickup_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL UNIQUE,
    donor_id INT NOT NULL,
    ngo_id INT NOT NULL,
    scheduled_at DATETIME NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'PICKED_UP', 'DELIVERED', 'COMPLETED', 'CANCELLED')
        NOT NULL DEFAULT 'PENDING',
    qr_code VARCHAR(80) NOT NULL UNIQUE,
    accepted_at DATETIME NULL,
    picked_up_at DATETIME NULL,
    delivered_at DATETIME NULL,
    completed_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pickups_donation
        FOREIGN KEY (donation_id) REFERENCES food_donations(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_pickups_donor
        FOREIGN KEY (donor_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_pickups_ngo
        FOREIGN KEY (ngo_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_pickups_status (status),
    INDEX idx_pickups_schedule (scheduled_at)
);

CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read, created_at)
);

CREATE TABLE reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    generated_by INT NULL,
    report_type VARCHAR(80) NOT NULL,
    file_path VARCHAR(500),
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reports_user
        FOREIGN KEY (generated_by) REFERENCES users(id)
        ON DELETE SET NULL
);

CREATE OR REPLACE VIEW monthly_donation_analytics AS
SELECT
    DATE_FORMAT(created_at, '%Y-%m') AS month_key,
    COUNT(*) AS total_donations,
    COALESCE(SUM(quantity_value), 0) AS estimated_food_saved_kg,
    SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_pickups,
    SUM(CASE WHEN status = 'EXPIRED' OR expiry_date < NOW() THEN 1 ELSE 0 END) AS expired_donations
FROM food_donations
GROUP BY DATE_FORMAT(created_at, '%Y-%m');

INSERT INTO users
(id, organization_name, contact_person, email, phone, address, password_hash, role, approved, active)
VALUES
(1, 'Food Rescue Admin Office', 'System Admin', 'admin@fooddonation.local', '+91 90000 00001',
 'Central Operations Office, City Center',
 '120000:37O57Bvtk9xM4oUyz/GXIA==:e49felnL6+NxobZHZa2jjej4G+04Nt4w2hwiQHXb45A=',
 'ADMIN', TRUE, TRUE),
(2, 'Green Leaf Restaurant', 'Anita Rao', 'donor@fooddonation.local', '+91 90000 00002',
 'MG Road, Bengaluru',
 '120000:bESvt4h/bcbpK1h4DnccSg==:Ys6FDshydcEyl4pB9kVLSK2W3TUwHABHRRc3dCvPwmg=',
 'DONOR', TRUE, TRUE),
(3, 'Helping Hands NGO', 'Rahul Mehta', 'ngo@fooddonation.local', '+91 90000 00003',
 'Indiranagar, Bengaluru',
 '120000:LcMGvQGKtxqPoc8QRsebUQ==:AoWrjc4dbgdjGjJTdVcPDEPM2VPAKGNIaJACJY2uLTI=',
 'NGO', TRUE, TRUE);

INSERT INTO admin (user_id, designation)
VALUES (1, 'System Administrator');

INSERT INTO donors (user_id, donor_type, license_number)
VALUES (2, 'Restaurant', 'FSSAI-REST-2026-001');

INSERT INTO ngos (user_id, registration_number, service_area, capacity_per_day, verified)
VALUES (3, 'NGO-BLR-2026-101', 'Bengaluru East', 300, TRUE);

INSERT INTO food_donations
(id, donor_id, food_name, quantity, quantity_value, food_type, preparation_date, expiry_date,
 pickup_address, handling_instructions, status, accepted_by_ngo_id)
VALUES
(1, 2, 'Vegetable Biryani', '60 kg', 60.00, 'Cooked Food', NOW(), DATE_ADD(NOW(), INTERVAL 8 HOUR),
 'Green Leaf Restaurant, MG Road, Bengaluru', 'Keep warm and collect in sealed containers.', 'AVAILABLE', NULL),
(2, 2, 'Bakery Snack Boxes', '120 packets', 42.00, 'Bakery', NOW(), DATE_ADD(NOW(), INTERVAL 14 HOUR),
 'Green Leaf Restaurant, MG Road, Bengaluru', 'Contains wheat and dairy.', 'ACCEPTED', 3);

INSERT INTO pickup_requests
(id, donation_id, donor_id, ngo_id, scheduled_at, status, qr_code, accepted_at)
VALUES
(1, 2, 2, 3, DATE_ADD(NOW(), INTERVAL 2 HOUR), 'ACCEPTED', 'FWDR-DEMO-2026-0001', NOW());

INSERT INTO notifications (user_id, title, message)
VALUES
(2, 'Welcome donor', 'Your donor account is active. Add surplus food from the Donations screen.'),
(3, 'Welcome NGO', 'Your NGO account is active. Search and accept food donations from the Available Food screen.'),
(2, 'Donation accepted', 'Helping Hands NGO accepted Bakery Snack Boxes.');

INSERT INTO reports (generated_by, report_type, file_path)
VALUES (1, 'INITIAL_SAMPLE', 'database/schema.sql');
