-- CUET E-Cash Database Schema (Corrected)
CREATE DATABASE IF NOT EXISTS CUET_E_CASH;
USE CUET_E_CASH;

-- User Table
CREATE TABLE user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Student','Officer','Admin') NOT NULL
);

-- Admin Table  
CREATE TABLE admin (
    admin_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES user(user_id)
);

-- Hall Table
CREATE TABLE hall (
    hall_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hall_name VARCHAR(100) NOT NULL,
    capacity INT,
    admin_id BIGINT,
    FOREIGN KEY (admin_id) REFERENCES admin(admin_id)
);

-- Officer Table
CREATE TABLE officer (
    officer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    added_by_admin_id BIGINT,
    user_id BIGINT,
    FOREIGN KEY (added_by_admin_id) REFERENCES admin(admin_id),
    FOREIGN KEY (user_id) REFERENCES user(user_id)
);

-- Student Table
CREATE TABLE student (
    student_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    roll_number VARCHAR(20) UNIQUE,
    department VARCHAR(50),
    batch INT NOT NULL,
    address VARCHAR(255),
    current_semester INT NOT NULL,
    mobile_no VARCHAR(20),
    hall_id BIGINT,
    user_id BIGINT,
    FOREIGN KEY (hall_id) REFERENCES hall(hall_id),
    FOREIGN KEY (user_id) REFERENCES user(user_id)
);

-- Notice Table
CREATE TABLE notice (
    notice_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    notice_type VARCHAR(50),
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    posted_at DATETIME NOT NULL,
    admin_id BIGINT,
    FOREIGN KEY (admin_id) REFERENCES Admin(admin_id)
);

-- Fee Structure Table (Combined Hall and Semester fees)
CREATE TABLE fee_structure (
    fee_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fee_type ENUM('HALL', 'SEMESTER') NOT NULL,
    hall_id BIGINT,
    batch INT,
    semester INT,
    department VARCHAR(50),
    amount DECIMAL(10, 2) NOT NULL,
    late_fine DECIMAL(10, 2),
    deadline DATE,
    created_by_admin_id BIGINT,
    FOREIGN KEY (hall_id) REFERENCES hall(hall_id),
    FOREIGN KEY (created_by_admin_id) REFERENCES admin(admin_id)
);

-- Payment Table (Updated to match our new model)
CREATE TABLE payment (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_type ENUM('SEMESTER', 'HALL', 'BOTH') NOT NULL,
    payment_method ENUM('BKASH', 'NAGAD', 'ROCKET', 'BANK_TRANSFER') NOT NULL,
    status ENUM('PENDING', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(255) UNIQUE NOT NULL,
    payment_reference VARCHAR(100),
    payment_date DATETIME NOT NULL,
    verified_date DATETIME,
    verified_by BIGINT,
    FOREIGN KEY (student_id) REFERENCES student(student_id),
    FOREIGN KEY (verified_by) REFERENCES officer(officer_id)
);

-- Exam Approval Table (Optional - for future use)
CREATE TABLE exam_approval (
    approval_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_date DATE,
    approval_date DATE,
    status ENUM('Pending','Approved','Rejected') NOT NULL DEFAULT 'Pending',
    approval_type ENUM('HallFee','SemesterFee') NOT NULL,
    officer_id BIGINT,
    payment_id BIGINT,
    FOREIGN KEY (officer_id) REFERENCES officer(officer_id),
    FOREIGN KEY (payment_id) REFERENCES payment(payment_id)
);

-- Insert default data
INSERT INTO user (email, password, role) VALUES 
('admin@cuet.ac.bd', '$2a$10$example_hashed_password', 'Admin'),
('officer@cuet.ac.bd', '$2a$10$example_hashed_password', 'Officer');

INSERT INTO admin (full_name, designation, user_id) VALUES 
('System Administrator', 'Admin', 1);

INSERT INTO hall (hall_name, capacity, admin_id) VALUES 
('Shaheed Abdur Rab Hall', 200, 1),
('Bangabandhu Sheikh Mujibur Rahman Hall', 250, 1),
('Shaheed Tajuddin Ahmad Hall', 180, 1);

INSERT INTO officer (full_name, designation, department, added_by_admin_id, user_id) VALUES 
('Default Officer', 'Assistant Provost', 'Administration', 1, 2);
