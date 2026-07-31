-- Make an existing user an admin.
-- 1. Sign up first with POST /auth/signup.
-- 2. Replace the email below with the account you want to use as admin.
-- 3. Run this SQL in H2 Console or MySQL.

UPDATE users
SET role = 'ADMIN'
WHERE email = 'min@email.com';

-- Check the result.
SELECT id, email, nickname, role, status, created_at
FROM users
WHERE email = 'min@email.com';
