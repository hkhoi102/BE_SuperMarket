-- Fix database constraints
-- Connect to your MySQL database and run these commands

-- 1. Drop the problematic unique constraint on active column
ALTER TABLE users DROP INDEX UK8wgglu6ar6vvw9akyokyn6nlh;

-- 2. Check if there are any other problematic constraints
SHOW INDEX FROM users;

-- 3. Clean up any duplicate entries with null values
DELETE FROM users WHERE email = '' OR email IS NULL;
DELETE FROM users WHERE phone_number = '' OR phone_number IS NULL;

-- 4. Verify the table structure
DESCRIBE users;
