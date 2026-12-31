-- Java verifies PBKDF2 in constant time. Never return a password in Workbench.
SET @mail=LOWER(TRIM(@customer_mail));
SELECT u.id, IF(p.user_id IS NULL,'Customer','Provider') AS account_role
FROM users u LEFT JOIN provider_accounts p ON p.user_id=u.id WHERE u.email=@mail;
SET @actor=(SELECT id FROM users WHERE email=@mail);
