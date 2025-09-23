-- Script to remove the remarks column from Payment table
-- This script will safely remove the remarks column if it exists

USE CUET_E_CASH;

-- Check current Payment table structure
DESCRIBE Payment;

-- Remove remarks column if it exists
-- Note: We'll use a conditional approach since MySQL doesn't support "DROP COLUMN IF EXISTS"
SET @sql = (
    SELECT CASE 
        WHEN COUNT(*) > 0 THEN 'ALTER TABLE Payment DROP COLUMN remarks'
        ELSE 'SELECT "Column remarks does not exist in Payment table" as message'
    END
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'CUET_E_CASH' 
    AND TABLE_NAME = 'Payment' 
    AND COLUMN_NAME = 'remarks'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verify the updated table structure
DESCRIBE Payment;

-- Show sample data to verify table is intact
SELECT COUNT(*) as total_payments FROM Payment;