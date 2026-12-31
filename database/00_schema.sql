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

