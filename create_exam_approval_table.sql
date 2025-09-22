-- Create ExamApproval table if it doesn't exist
-- Run this script to ensure the table exists with correct structure

USE CUET_E_CASH;

-- Drop table if it exists (for clean recreation)
DROP TABLE IF EXISTS ExamApproval;

-- Create ExamApproval table with correct structure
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

-- Verify table structure
DESCRIBE ExamApproval;

-- Check if table exists and is empty
SELECT COUNT(*) as record_count FROM ExamApproval;
