-- Seed initial default sample data for Customer Order & Invoice Management System

-- Insert Customers (if not already existing)
INSERT INTO customers (customer_id, password, email, credit) VALUES
(101, 'pass101', 'rahul@gmail.com', 500000.00),
(102, 'pass102', 'priya@gmail.com', 800000.00),
(103, 'pass103', 'amit@gmail.com', 300000.00),
(104, 'pass104', 'sneh@gmail.com', 1000000.00),
(105, 'pass105', 'vikram@gmail.com', 150000.00)
ON CONFLICT (customer_id) DO NOTHING;

-- Insert Products (if not already existing)
INSERT INTO products (product_no, price, stock) VALUES
('P101', 75000.00, 20),
('P102', 45000.00, 15),
('P103', 15000.00, 50),
('P104', 25000.00, 30),
('P105', 120000.00, 5)
ON CONFLICT (product_no) DO NOTHING;
