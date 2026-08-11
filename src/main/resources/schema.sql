-- Schema creation for Customer Order & Invoice Management System
-- Database: PostgreSQL

CREATE TABLE IF NOT EXISTS customers (
    customer_id BIGINT PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    credit NUMERIC(15, 2) NOT NULL CHECK (credit >= 0)
);

CREATE TABLE IF NOT EXISTS products (
    product_no VARCHAR(50) PRIMARY KEY,
    price NUMERIC(15, 2) NOT NULL CHECK (price > 0),
    stock INT NOT NULL CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS orders (
    order_no BIGSERIAL PRIMARY KEY,
    order_date DATE NOT NULL,
    customer_id BIGINT NOT NULL REFERENCES customers(customer_id) ON DELETE RESTRICT,
    product_no VARCHAR(50) NOT NULL REFERENCES products(product_no) ON DELETE RESTRICT,
    quantity INT NOT NULL CHECK (quantity > 0)
);
