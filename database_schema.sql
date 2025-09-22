-- CUET E-Cash Database Schema (Corrected)
CREATE DATABASE IF NOT EXISTS CUET_E_CASH;
USE CUET_E_CASH;

-- User Table
CREATE TABLE User (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Student','Officer','Admin') NOT NULL
);

-- Admin Table  
CREATE TABLE Admin (
    admin_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
);

-- Hall Table
CREATE TABLE Hall (
    hall_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hall_name VARCHAR(100) NOT NULL,
    capacity INT,
    admin_id BIGINT,
    FOREIGN KEY (admin_id) REFERENCES Admin(admin_id)
);

-- Officer Table
CREATE TABLE Officer (
    officer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    added_by_admin_id BIGINT,
    user_id BIGINT,
    FOREIGN KEY (added_by_admin_id) REFERENCES Admin(admin_id),
    FOREIGN KEY (user_id) REFERENCES User(user_id)
);

-- Student Table
CREATE TABLE Student (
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
    FOREIGN KEY (hall_id) REFERENCES Hall(hall_id),
    FOREIGN KEY (user_id) REFERENCES User(user_id)
);

-- Notice Table
CREATE TABLE Notice (
    notice_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    notice_type VARCHAR(50),
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    posted_at DATETIME NOT NULL,
    admin_id BIGINT,
    FOREIGN KEY (admin_id) REFERENCES Admin(admin_id)
);

-- Fee Structure Table (Combined Hall and Semester fees)
CREATE TABLE FeeStructure (
    fee_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fee_type ENUM('HALL', 'SEMESTER') NOT NULL,
    hall_id BIGINT,
    batch INT,
    department VARCHAR(50),
    amount DECIMAL(10, 2) NOT NULL,
    late_fine DECIMAL(10, 2),
    deadline DATE,
    created_by_admin_id BIGINT,
    FOREIGN KEY (hall_id) REFERENCES Hall(hall_id),
    FOREIGN KEY (created_by_admin_id) REFERENCES Admin(admin_id)
);

-- Payment Table (Updated to match our new model)
CREATE TABLE Payment (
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
    remarks VARCHAR(500),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (verified_by) REFERENCES Officer(officer_id)
);

-- Exam Approval Table (Optional - for future use)
CREATE TABLE ExamApproval (
    approval_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_date DATE,
    approval_date DATE,
    status ENUM('Pending','Approved','Rejected') NOT NULL DEFAULT 'Pending',
    approval_type ENUM('HallFee','SemesterFee') NOT NULL,
    officer_id BIGINT,
    payment_id BIGINT,
    FOREIGN KEY (officer_id) REFERENCES Officer(officer_id),
    FOREIGN KEY (payment_id) REFERENCES Payment(payment_id)
);

-- Insert default data
INSERT INTO User (email, password, role) VALUES 
('admin@cuet.ac.bd', '$2a$10$example_hashed_password', 'Admin'),
('officer@cuet.ac.bd', '$2a$10$example_hashed_password', 'Officer');

INSERT INTO Admin (full_name, designation, user_id) VALUES 
('System Administrator', 'Admin', 1);

INSERT INTO Hall (hall_name, capacity, admin_id) VALUES 
('Shaheed Abdur Rab Hall', 200, 1),
('Bangabandhu Sheikh Mujibur Rahman Hall', 250, 1),
('Shaheed Tajuddin Ahmad Hall', 180, 1);

INSERT INTO Officer (full_name, designation, department, added_by_admin_id, user_id) VALUES 
('Default Officer', 'Assistant Provost', 'Administration', 1, 2);
