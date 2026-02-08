-- Simple SQL script to fix Flyway checksum mismatches
-- Run this against the clients_db database

-- Delete the problematic migration records
-- Flyway will re-run them with the new checksums
DELETE FROM flyway_schema_history WHERE version IN ('2', '3');

-- Verify the remaining migrations
SELECT version, description, type, installed_on, success 
FROM flyway_schema_history 
ORDER BY installed_rank;
