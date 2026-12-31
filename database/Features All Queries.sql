-- SETYU   /   FEATURES ALL QUERIES
-- Local Service Marketplace                                      MySQL 8
-- -----------------------------------------------------------------------
-- 00-01   Setup and reference categories (persistent)
-- 02-05   Registration, login, logout and customer profile
-- 06-08   Provider skills, experience and service listings
-- 09-12   Discovery, categories, keyword search and filters
-- 13-17   Requests, bookings, checkout simulation, completion and reviews
--
-- Preview only on the live connection. Do not execute this file there.
-- Use a new, disposable server on a port other than 3306 for the full demo.
-- Opt in on that isolated connection only by running SET @setyu_demo=1;
-- Run the whole file in order. Sections 02-17 share a transaction and
-- end with ROLLBACK. If interrupted, roll back and disconnect.
-- Setup changes in 00-01 persist independently of the demo rollback.

-- ======================================================================
-- 00 SCHEMA
-- ======================================================================
CREATE DATABASE IF NOT EXISTS localservicemarketplace CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE localservicemarketplace;
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS customer_profiles (
    user_id INT PRIMARY KEY,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120),
    phone VARCHAR(30),
    birth_date DATE,
    language_name VARCHAR(80),
    photo MEDIUMBLOB,
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS provider_accounts (
    user_id INT PRIMARY KEY,
    CONSTRAINT fk_provider_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS market_categories (
 label VARCHAR(100) PRIMARY KEY, position_no INT NOT NULL
);
CREATE TABLE IF NOT EXISTS service_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    preferred_date DATE NOT NULL,
    time_window VARCHAR(100) NOT NULL,
    location VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_requests_user_created (user_id, created_at),
    CONSTRAINT fk_request_category FOREIGN KEY (category) REFERENCES market_categories(label),
    CHECK (status IN ('Pending','Assigned','Confirmed','Cancelled','Completed')),
    CONSTRAINT fk_request_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bookings (
    request_id INT PRIMARY KEY,
    provider_id INT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    cancelled_at TIMESTAMP NULL,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    review VARCHAR(500),
    FOREIGN KEY (request_id) REFERENCES service_requests(id),
    FOREIGN KEY (provider_id) REFERENCES provider_accounts(user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer_addresses (
 user_id INT PRIMARY KEY, address_line VARCHAR(300) NOT NULL,
 FOREIGN KEY(user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS provider_entries (
 id INT AUTO_INCREMENT PRIMARY KEY, provider_id INT NOT NULL, kind VARCHAR(20) NOT NULL,
 title VARCHAR(100) NOT NULL, category VARCHAR(100), amount DECIMAL(10,2),
 details VARCHAR(1000), area VARCHAR(100), active BOOLEAN NOT NULL,
 start_year INT, end_year INT,
 FOREIGN KEY(provider_id) REFERENCES provider_accounts(user_id),
 FOREIGN KEY(category) REFERENCES market_categories(label),
 UNIQUE(provider_id,kind,title),
 CHECK (kind IN ('Listing','Skill','Experience')), CHECK (amount IS NULL OR amount>0), CHECK (end_year>=start_year)
);
CREATE TABLE IF NOT EXISTS booking_terms (
 request_id INT PRIMARY KEY, service_title VARCHAR(100) NOT NULL, amount DECIMAL(10,2) NOT NULL,
 checkout_id VARCHAR(255) UNIQUE, paid_at TIMESTAMP NULL, attempt INT NOT NULL DEFAULT 0,
 FOREIGN KEY(request_id) REFERENCES bookings(request_id)
);



-- ======================================================================
-- 01 CATEGORIES
-- ======================================================================
USE localservicemarketplace;
INSERT INTO market_categories(label,position_no) SELECT 'Laptop & IT Repair',1 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Laptop & IT Repair');
INSERT INTO market_categories(label,position_no) SELECT 'Electrical & Wiring',2 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Electrical & Wiring');
INSERT INTO market_categories(label,position_no) SELECT 'Plumbing & Pipework',3 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Plumbing & Pipework');
INSERT INTO market_categories(label,position_no) SELECT 'Home Appliances',4 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Home Appliances');
INSERT INTO market_categories(label,position_no) SELECT 'Deep Cleaning',5 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Deep Cleaning');
INSERT INTO market_categories(label,position_no) SELECT 'Carpentry & Woodwork',6 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Carpentry & Woodwork');

-- ======================================================================
-- 02 US01 REGISTRATION
-- ======================================================================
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


-- ======================================================================
-- 03 US02 LOGIN
-- ======================================================================
-- Java verifies PBKDF2 in constant time. Never return a password in Workbench.
SET @mail=LOWER(TRIM(@customer_mail));
SELECT u.id, IF(p.user_id IS NULL,'Customer','Provider') AS account_role
FROM users u LEFT JOIN provider_accounts p ON p.user_id=u.id WHERE u.email=@mail;
SET @actor=(SELECT id FROM users WHERE email=@mail);


-- ======================================================================
-- 04 US03 LOGOUT
-- ======================================================================
-- Logout disposes the authenticated Java window. No persisted session table.
SET @actor=NULL;
SELECT @actor IS NULL AS signed_out;


-- ======================================================================
-- 05 US04 CUSTOMER PROFILE
-- ======================================================================
SET @actor=@customer;
INSERT INTO customer_profiles(user_id,first_name,last_name,phone,language_name)
SELECT id,'Fixture','Customer','+16502530000','English' FROM users u WHERE id=@actor AND NOT EXISTS (SELECT 1 FROM provider_accounts p WHERE p.user_id=u.id);
UPDATE users SET username='Updated Customer',email=CONCAT(@run,'-updated@example.invalid') WHERE id=@actor AND email=@customer_mail;
UPDATE customer_profiles SET first_name='Updated',photo=FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=') WHERE user_id=@actor;
INSERT INTO customer_addresses(user_id,address_line) SELECT @actor,'Demo Street' WHERE @actor IS NOT NULL;
UPDATE customer_addresses SET address_line='Demo Square' WHERE user_id=@actor;
SELECT u.username,u.email,p.phone,p.birth_date,p.language_name,OCTET_LENGTH(p.photo) AS photo_bytes,a.address_line FROM users u JOIN customer_profiles p ON p.user_id=u.id JOIN customer_addresses a ON a.user_id=u.id WHERE u.id=@actor;
UPDATE customer_profiles SET photo=NULL WHERE user_id=@actor;


-- ======================================================================
-- 06 US05 SKILL
-- ======================================================================
INSERT INTO provider_entries(active,provider_id,kind,title) SELECT TRUE,user_id,'Skill','Plumber' FROM provider_accounts WHERE user_id=@worker;
SET @skill=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Plumber updated' WHERE id=@skill AND provider_id=@worker AND kind='Skill';
SELECT id,title,details,active FROM provider_entries WHERE id=@skill AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@skill AND provider_id=@worker AND kind='Skill';
ROLLBACK TO SAVEPOINT before_remove;


-- ======================================================================
-- 07 US06 EXPERIENCE
-- ======================================================================
INSERT INTO provider_entries(active,provider_id,kind,title,details,start_year,end_year) SELECT TRUE,user_id,'Experience','Repairs','Repairs',2020,2021 FROM provider_accounts WHERE user_id=@worker;
SET @experience=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Repairs updated' WHERE id=@experience AND provider_id=@worker AND kind='Experience';
SELECT id,title,details,active FROM provider_entries WHERE id=@experience AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@experience AND provider_id=@worker AND kind='Experience';
ROLLBACK TO SAVEPOINT before_remove;


-- ======================================================================
-- 08 US07 LISTING
-- ======================================================================
SET @category='Plumbing & Pipework';
INSERT INTO provider_entries(active,provider_id,kind,title,category,amount,details,area) SELECT TRUE,user_id,'Listing','Tap repair',@category,25.00,'Tap service','Patan' FROM provider_accounts WHERE user_id=@worker;
SET @listing=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Tap repair updated' WHERE id=@listing AND provider_id=@worker AND kind='Listing';
SELECT id,title,details,active FROM provider_entries WHERE id=@listing AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@listing AND provider_id=@worker AND kind='Listing';
ROLLBACK TO SAVEPOINT before_remove;


-- ======================================================================
-- 09 US08 DISCOVERY
-- ======================================================================
SELECT u.username,e.title,e.amount,e.area FROM provider_entries e JOIN users u ON u.id=e.provider_id
WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND EXISTS(SELECT 1 FROM provider_entries s WHERE s.provider_id=e.provider_id AND s.kind='Skill');


-- ======================================================================
-- 10 US09 CATEGORIES
-- ======================================================================
SELECT label FROM market_categories ORDER BY position_no,label;
SELECT e.id,e.title FROM provider_entries e JOIN market_categories c ON c.label=e.category WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND c.label=@category;


-- ======================================================================
-- 11 US10 KEYWORD
-- ======================================================================
SET @keyword='tap';
SELECT e.id,e.title FROM provider_entries e JOIN users u ON u.id=e.provider_id WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND LOCATE(LOWER(@keyword),LOWER(CONCAT_WS(' ',e.title,e.details,e.category,u.username)))>0;


-- ======================================================================
-- 12 US11 FILTERS
-- ======================================================================
SET @maximum=30,@minimum_stars=0,@area='Patan';
SELECT e.id,e.title,e.amount,COALESCE(r.stars,0) AS rating FROM provider_entries e
LEFT JOIN (SELECT provider_id,AVG(rating) AS stars FROM bookings GROUP BY provider_id) r ON r.provider_id=e.provider_id
WHERE e.provider_id=@worker AND e.active=1 AND e.kind='Listing' AND e.amount<=@maximum AND COALESCE(r.stars,0)>=@minimum_stars AND LOCATE(LOWER(@area),LOWER(e.area))>0;


-- ======================================================================
-- 13 US12 REQUESTS
-- ======================================================================
INSERT INTO service_requests(user_id,category,title,description,preferred_date,time_window,location)
SELECT u.id,c.label,'Fixture tap','Repair a tap',CURRENT_DATE,'Morning','Demo Street' FROM users u JOIN market_categories c ON c.label=@category WHERE u.id=@customer AND NOT EXISTS(SELECT 1 FROM provider_accounts p WHERE p.user_id=u.id);
SET @request=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE service_requests SET location='Demo Square' WHERE id=@request AND user_id=@customer AND status='Pending';
SELECT id,category,title,description,preferred_date,time_window,location,status FROM service_requests WHERE id=@request AND user_id=@customer;


-- ======================================================================
-- 14 US13 MANAGE BOOKING
-- ======================================================================
SELECT status FROM service_requests WHERE id=@request AND user_id=@customer FOR UPDATE;
INSERT INTO bookings(request_id,provider_id)
SELECT s.id,e.provider_id FROM service_requests s JOIN provider_entries e ON e.category=s.category
WHERE s.id=@request AND s.user_id=@customer AND s.status='Pending' AND s.preferred_date>=CURRENT_DATE AND e.id=@listing AND e.kind='Listing' AND e.active=1 AND e.provider_id=@worker AND EXISTS(SELECT 1 FROM provider_entries sk WHERE sk.provider_id=@worker AND sk.kind='Skill');
INSERT INTO booking_terms(request_id,service_title,amount) SELECT b.request_id,e.title,e.amount FROM bookings b JOIN provider_entries e ON e.provider_id=b.provider_id WHERE b.request_id=@request AND e.id=@listing;
UPDATE service_requests SET status='Assigned' WHERE id=@request AND user_id=@customer AND status='Pending' AND EXISTS(SELECT 1 FROM bookings WHERE request_id=@request);
SAVEPOINT before_cancel;
UPDATE service_requests s JOIN bookings b ON b.request_id=s.id JOIN booking_terms t ON t.request_id=s.id SET s.status='Cancelled',b.cancelled_at=NOW() WHERE s.id=@request AND b.request_id=@request AND s.user_id=@customer AND s.status IN ('Assigned','Confirmed') AND t.checkout_id IS NULL AND t.paid_at IS NULL;
SELECT status FROM service_requests WHERE id=@request;
ROLLBACK TO SAVEPOINT before_cancel;
UPDATE service_requests s JOIN bookings b ON b.request_id=s.id SET s.status='Confirmed',b.confirmed_at=NOW() WHERE s.id=@request AND b.request_id=@request AND b.provider_id=@worker AND s.status='Assigned' AND s.preferred_date>=CURRENT_DATE;


-- ======================================================================
-- 15 US14 CHECKOUT
-- ======================================================================
-- Database lifecycle only. Production payment status must come from a verified Stripe response.
SELECT t.amount,t.paid_at FROM booking_terms t JOIN service_requests s ON s.id=t.request_id WHERE s.user_id=@customer AND s.id=@request AND s.status='Confirmed' FOR UPDATE;
UPDATE booking_terms SET checkout_id=CONCAT('cs_test_',REPLACE(@run,'-','')) WHERE request_id=@request AND checkout_id IS NULL AND paid_at IS NULL;
SAVEPOINT before_expiry;
UPDATE booking_terms SET checkout_id=NULL,attempt=attempt+1 WHERE request_id=@request AND paid_at IS NULL AND checkout_id IS NOT NULL;
ROLLBACK TO SAVEPOINT before_expiry;
UPDATE booking_terms SET paid_at=NOW() WHERE request_id=@request AND checkout_id=CONCAT('cs_test_',REPLACE(@run,'-','')) AND paid_at IS NULL;
SELECT paid_at IS NOT NULL AS simulated_paid FROM booking_terms WHERE request_id=@request;


-- ======================================================================
-- 16 US15 COMPLETION
-- ======================================================================
UPDATE service_requests s JOIN bookings b ON b.request_id=s.id SET s.status='Completed',b.completed_at=NOW() WHERE s.id=@request AND b.request_id=@request AND b.provider_id=@worker AND s.status='Confirmed' AND s.preferred_date<=CURRENT_DATE AND b.completed_at IS NULL;
SELECT s.status,b.completed_at FROM service_requests s JOIN bookings b ON b.request_id=s.id WHERE s.id=@request AND s.user_id=@customer;


-- ======================================================================
-- 17 US16 REVIEW
-- ======================================================================
SET @stars=5;
UPDATE bookings b JOIN service_requests s ON s.id=b.request_id SET b.rating=@stars,b.review='Fixture review' WHERE b.request_id=@request AND s.user_id=@customer AND s.status='Completed' AND b.rating IS NULL AND @stars BETWEEN 1 AND 5;
SELECT b.request_id,b.rating,b.review FROM bookings b WHERE b.request_id=@request AND b.provider_id=@worker;
ROLLBACK;
SELECT COUNT(*) AS remaining_demo_users FROM users WHERE id IN (@customer,@worker);
SET @customer=NULL,@worker=NULL,@actor=NULL,@request=NULL,@listing=NULL,@run=NULL,@setyu_demo=NULL;
Use localservicemarketplace;
Show tables;



select * from market_categories;

describe provider_accounts;







-- categories Table: 
-- category_id	int	NO	PRI		auto_increment
-- category_name	varchar(100)	NO	MUL		
-- category_icon	varchar(255)	YES			
-- parent_category_id	int	YES	MUL

-- products Table:
-- product_id	int	NO	PRI		auto_increment
-- product_title	varchar(150)	NO			
-- product_description	text	YES			
-- product_image	varchar(255)	YES			
-- product_price	decimal(10,2)	YES			
-- product_rating	decimal(3,2)	YES

-- reviews Table:
-- review_id	int	NO	PRI		auto_increment
-- service_id	int	NO	MUL		
-- user_id	int	NO			
-- rating	int	NO			
-- review_title	varchar(150)	YES			
-- review_comment	text	YES			
-- created_at	timestamp	YES		CURRENT_TIMESTAMP	DEFAULT_GENERATED

-- services Table:
-- service_id	int	NO	PRI		auto_increment
-- provider_id	int	NO	MUL		
-- service_title	varchar(150)	NO			
-- service_description	text	NO			
-- service_category	varchar(100)	NO			
-- service_price	decimal(10,2)	NO			
-- service_image	varchar(255)	YES			
-- status	enum('Active','Inactive')	YES		Active	
-- created_at	timestamp	YES		CURRENT_TIMESTAMP	DEFAULT_GENERATED
-- updated_at	timestamp	YES		CURRENT_TIMESTAMP	DEFAULT_GENERATED on update CURRENT_TIMESTAMP
-- category_id	int	YES	MUL


-- users table:
-- 

describe market_categories;
describe users;
