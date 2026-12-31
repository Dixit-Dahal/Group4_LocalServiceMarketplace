-- Run 02 through 17 in order on one isolated connection. No real accounts.
USE localservicemarketplace;
START TRANSACTION;
SET @run = IF(@setyu_demo=1 AND @@port<>3306, UUID(), NULL);
SET @customer_mail = CONCAT(@run,'-customer@example.invalid');
SET @worker_mail = CONCAT(@run,'-provider@example.invalid');
-- Random unverifiable placeholders for SQL-only fixtures. Java generates real salted hashes.
INSERT INTO users(username,email,password)
SELECT 'Fixture Customer',@customer_mail,CONCAT('PBKDF2-SHA256$600000$',TO_BASE64(RANDOM_BYTES(16)),'$',TO_BASE64(RANDOM_BYTES(32))) WHERE @run IS NOT NULL;
SET @customer = (SELECT id FROM users WHERE email=@customer_mail);
INSERT INTO users(username,email,password)
SELECT 'Fixture Provider',@worker_mail,CONCAT('PBKDF2-SHA256$600000$',TO_BASE64(RANDOM_BYTES(16)),'$',TO_BASE64(RANDOM_BYTES(32))) WHERE @run IS NOT NULL;
SET @worker = (SELECT id FROM users WHERE email=@worker_mail);
INSERT INTO provider_accounts(user_id) SELECT @worker WHERE @worker IS NOT NULL;
SELECT COUNT(*) AS duplicate_matches FROM users WHERE email=@customer_mail;
