-- Script to fix the FeeStructure table
-- This will remove the remarks column if it exists and add the semester column if missing

USE CUET_E_CASH;

-- Check current table structure
DESCRIBE FeeStructure;

-- Add semester column if it doesn't exist
ALTER TABLE FeeStructure 
ADD COLUMN IF NOT EXISTS semester INT AFTER batch;

-- Remove remarks column if it exists
-- Note: MySQL doesn't support "DROP COLUMN IF EXISTS", so we need to check first
SET @sql = (
    SELECT CASE 
        WHEN COUNT(*) > 0 THEN 'ALTER TABLE FeeStructure DROP COLUMN remarks'
        ELSE 'SELECT "Column remarks does not exist" as message'
    END
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'CUET_E_CASH' 
    AND TABLE_NAME = 'FeeStructure' 
    AND COLUMN_NAME = 'remarks'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verify the final table structure
DESCRIBE FeeStructure;

-- Show sample data to verify
SELECT COUNT(*) as total_fee_structures FROM FeeStructure;