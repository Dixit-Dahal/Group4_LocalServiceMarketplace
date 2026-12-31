SET @actor=@customer;
INSERT INTO customer_profiles(user_id,first_name,last_name,phone,language_name)
SELECT id,'Fixture','Customer','+16502530000','English' FROM users u WHERE id=@actor AND NOT EXISTS (SELECT 1 FROM provider_accounts p WHERE p.user_id=u.id);
UPDATE users SET username='Updated Customer',email=CONCAT(@run,'-updated@example.invalid') WHERE id=@actor AND email=@customer_mail;
UPDATE customer_profiles SET first_name='Updated',photo=FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=') WHERE user_id=@actor;
INSERT INTO customer_addresses(user_id,address_line) SELECT @actor,'Demo Street' WHERE @actor IS NOT NULL;
UPDATE customer_addresses SET address_line='Demo Square' WHERE user_id=@actor;
SELECT u.username,u.email,p.phone,p.birth_date,p.language_name,OCTET_LENGTH(p.photo) AS photo_bytes,a.address_line FROM users u JOIN customer_profiles p ON p.user_id=u.id JOIN customer_addresses a ON a.user_id=u.id WHERE u.id=@actor;
UPDATE customer_profiles SET photo=NULL WHERE user_id=@actor;
