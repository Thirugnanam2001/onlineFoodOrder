-- Automatically provision microservices schemas on startup
CREATE DATABASE IF NOT EXISTS camunda_db;

CREATE DATABASE IF NOT EXISTS order_db;
USE order_db;

CREATE TABLE orders (
    id VARCHAR(36) PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    item VARCHAR(255) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
);


CREATE DATABASE IF NOT EXISTS payment_db;
USE payment_db;

CREATE TABLE payments (
    id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    transaction_id VARCHAR(255),
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    payment_method VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX uq_order_id (order_id),
    INDEX idx_status (status)
);

CREATE DATABASE IF NOT EXISTS kitchen_db;
USE kitchen_db;

CREATE TABLE kitchen_tickets (
    id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    INDEX idx_order_id (order_id),
    INDEX idx_status (status)
);

CREATE TABLE ticket_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id VARCHAR(36) NOT NULL,
    menu_item_id VARCHAR(36) NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_ticket_items_tickets FOREIGN KEY (ticket_id) REFERENCES kitchen_tickets(id) ON DELETE CASCADE,
    INDEX idx_ticket_id (ticket_id)
);

CREATE DATABASE IF NOT EXISTS delivery_db;
USE delivery_db;

CREATE TABLE deliveries (
    id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    driver_id VARCHAR(36),
    delivery_address VARCHAR(500) NOT NULL,
    status VARCHAR(32) NOT NULL,
    dispatched_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL,
    UNIQUE INDEX uq_order_id (order_id),
    INDEX idx_driver (driver_id),
    INDEX idx_status (status)
);

