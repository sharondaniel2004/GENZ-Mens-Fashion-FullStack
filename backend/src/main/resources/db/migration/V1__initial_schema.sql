-- =============================================================================
-- GENZ Men's Fashion & Custom Stitching
-- Flyway Migration V1: Initial Relational Schema (MySQL 8.x)
-- =============================================================================

CREATE TABLE admins (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL DEFAULT 'ROLE_ADMIN',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_admins_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    email VARCHAR(160) NOT NULL,
    city VARCHAR(100) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_customers_email_mobile UNIQUE (email, mobile_number),
    INDEX idx_customers_email (email),
    INDEX idx_customers_mobile (mobile_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sku VARCHAR(60) NULL,
    product_name VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    available_sizes VARCHAR(120) NOT NULL,
    available_colours VARCHAR(255) NOT NULL,
    image_url VARCHAR(500) NULL,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_products_sku UNIQUE (sku),
    INDEX idx_products_category_active (category, active),
    INDEX idx_products_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    alt_text VARCHAR(200) NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    INDEX idx_product_images_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE appointments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference_code VARCHAR(40) NOT NULL,
    idempotency_key VARCHAR(80) NULL,
    customer_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    email VARCHAR(160) NOT NULL,
    service_type VARCHAR(80) NOT NULL DEFAULT 'Custom Stitching Consultation',
    preferred_shirt_style VARCHAR(80) NOT NULL,
    fabric_preference VARCHAR(100) NULL,
    collar_preference VARCHAR(80) NULL,
    sleeve_preference VARCHAR(80) NULL,
    measurements TEXT NULL,
    preferred_date DATE NOT NULL,
    preferred_time VARCHAR(40) NOT NULL,
    additional_requirements TEXT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    notification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    notification_error VARCHAR(500) NULL,
    notification_attempts INT NOT NULL DEFAULT 0,
    last_notification_attempt_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_appointments_reference UNIQUE (reference_code),
    CONSTRAINT uk_appointments_idempotency UNIQUE (idempotency_key),
    CONSTRAINT fk_appointments_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    INDEX idx_appointments_status (status),
    INDEX idx_appointments_date (preferred_date),
    INDEX idx_appointments_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE order_enquiries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference_code VARCHAR(40) NOT NULL,
    idempotency_key VARCHAR(80) NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(120) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    email VARCHAR(160) NOT NULL,
    notes TEXT NULL,
    total_estimated_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    notification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    notification_error VARCHAR(500) NULL,
    notification_attempts INT NOT NULL DEFAULT 0,
    last_notification_attempt_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_order_enquiries_reference UNIQUE (reference_code),
    CONSTRAINT uk_order_enquiries_idempotency UNIQUE (idempotency_key),
    CONSTRAINT fk_order_enquiries_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    INDEX idx_order_enquiries_status (status),
    INDEX idx_order_enquiries_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE order_enquiry_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_enquiry_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name_snapshot VARCHAR(160) NOT NULL,
    unit_price_snapshot DECIMAL(10, 2) NOT NULL,
    selected_size VARCHAR(30) NOT NULL,
    selected_colour VARCHAR(60) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_items_enquiry FOREIGN KEY (order_enquiry_id) REFERENCES order_enquiries (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products (id),
    INDEX idx_order_items_enquiry (order_enquiry_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contact_enquiries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference_code VARCHAR(40) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    mobile_number VARCHAR(20) NULL,
    email VARCHAR(160) NOT NULL,
    subject VARCHAR(160) NOT NULL,
    message TEXT NOT NULL,
    notification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    notification_error VARCHAR(500) NULL,
    notification_attempts INT NOT NULL DEFAULT 0,
    last_notification_attempt_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_contact_enquiries_reference UNIQUE (reference_code),
    INDEX idx_contact_enquiries_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
