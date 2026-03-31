
DROP DATABASE IF EXISTS phone_store_db;
CREATE DATABASE phone_store_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE phone_store_db;

-- 1) users
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password VARCHAR(255) NOT NULL,
  phone VARCHAR(20),
  address VARCHAR(255),
  role ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
  UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB;

-- 2) categories
CREATE TABLE categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  UNIQUE KEY uq_categories_name (name)
) ENGINE=InnoDB;

-- 3) products
CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  brand VARCHAR(100),
  storage VARCHAR(50),
  color VARCHAR(50),
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  stock INT NOT NULL DEFAULT 0,
  description TEXT,
  category_id INT NOT NULL,
  KEY idx_products_category_id (category_id),
  CONSTRAINT fk_products_category
    FOREIGN KEY (category_id) REFERENCES categories(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4) orders
CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  total_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  status ENUM('PENDING','SHIPPING','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_orders_user_id (user_id),
  CONSTRAINT fk_orders_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5) order_details
CREATE TABLE order_details (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  KEY idx_order_details_order_id (order_id),
  KEY idx_order_details_product_id (product_id),
  CONSTRAINT fk_order_details_order
    FOREIGN KEY (order_id) REFERENCES orders(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_order_details_product
    FOREIGN KEY (product_id) REFERENCES products(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =========================
-- Advanced features upgrade:
--   - flash_sales
--   - coupons
--   - orders.coupon_code, orders.discount_amount
-- =========================

-- 1) Orders discount fields
ALTER TABLE orders
  ADD COLUMN coupon_code VARCHAR(50) NULL
  AFTER user_id;

ALTER TABLE orders
  ADD COLUMN discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00
  AFTER total_price;

-- 2) Flash sales
-- One flash sale per product at a time (enforced by UNIQUE product_id).
CREATE TABLE IF NOT EXISTS flash_sales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  product_id INT NOT NULL,
  discount_percent DECIMAL(5,2) NOT NULL,
  quantity_available INT NOT NULL DEFAULT 0,
  start_at DATETIME NOT NULL,
  end_at DATETIME NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_flash_sales_product_id (product_id),
  KEY idx_flash_sales_time (start_at, end_at),
  CONSTRAINT fk_flash_sales_product
    FOREIGN KEY (product_id) REFERENCES products(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3) Coupons
CREATE TABLE IF NOT EXISTS coupons (
  id INT AUTO_INCREMENT PRIMARY KEY,
  coupon_code VARCHAR(50) NOT NULL,
  discount_percent DECIMAL(5,2) NOT NULL,
  expiry_date DATE NOT NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_coupons_code (coupon_code),
  KEY idx_coupons_expiry (expiry_date)
) ENGINE=InnoDB;

-- =========================
-- Seed data (demo)
-- =========================

-- 1) Categories
INSERT INTO categories(id, name) VALUES
  (1, 'iPhone'),
  (2, 'Samsung');

-- 2) Products (brand/storage/color/price/stock)
INSERT INTO products(id, name, brand, storage, color, price, stock, description, category_id) VALUES
  (1, 'iPhone 13 128GB', 'iPhone', '128GB', 'Black', 15000000, 19, 'iPhone 13 - bản 128GB', 1),
  (2, 'iPhone 13 256GB', 'iPhone', '256GB', 'Blue', 18000000, 15, 'iPhone 13 - bản 256GB', 1),
  (3, 'iPhone 14 128GB', 'iPhone', '128GB', 'Red', 20000000, 9, 'iPhone 14 - bản 128GB', 1),
  (4, 'Samsung Galaxy S21 128GB', 'Samsung', '128GB', 'Phantom', 12000000, 18, 'Galaxy S21 - 128GB', 2),
  (5, 'Samsung Galaxy S22 256GB', 'Samsung', '256GB', 'Green', 17000000, 11, 'Galaxy S22 - 256GB', 2),
  (6, 'Samsung Galaxy A54 128GB', 'Samsung', '128GB', 'Awesome Black', 9500000, 23, 'Galaxy A54 - 128GB', 2);

-- 3) Users

-- TÀI KHOẢN ADMIN
--   Email:        admin@example.com
--   Mật khẩu:     admin123
--
--  TÀI KHOẢN KHÁCH (demo)
--   cust123@example.com / mật khẩu gốc: cust123
--   cust456@example.com / mật khẩu gốc: cust456
--
-- Bảng tra hash (jBCrypt) tương ứng:
--   admin123 -> $2a$10$/YZJjPtM3wnGApnVjKjHUOchhEFg2J.Aacjjb.el4cBDoKJYRZgW2
--   cust123  -> $2a$10$r1izxI6bvmGZ8Uw84WdnjOJTyGoqGYuodstMl87DjkjzgPb4LBnLG
--   cust456  -> $2a$10$yeWyO3JQttUg2nwsFTgrSeXguplR4RBHLB35iAjdrzej43oXVlgcO
INSERT INTO users(id, name, email, password, phone, address, role) VALUES
  -- id=1 ADMIN: email admin@example.com, mật khẩu đăng nhập = admin123 (đã hash trong cột password)
  (1, 'Admin', 'admin@example.com', '$2a$10$/YZJjPtM3wnGApnVjKjHUOchhEFg2J.Aacjjb.el4cBDoKJYRZgW2', '0901234567', 'HN', 'ADMIN'),
  (2, 'Nguyen Van A', 'cust123@example.com', '$2a$10$r1izxI6bvmGZ8Uw84WdnjOJTyGoqGYuodstMl87DjkjzgPb4LBnLG', '0912345678', 'HCM', 'CUSTOMER'),
  (3, 'Tran Thi B', 'cust456@example.com', '$2a$10$yeWyO3JQttUg2nwsFTgrSeXguplR4RBHLB35iAjdrzej43oXVlgcO', '0987654321', 'Da Nang', 'CUSTOMER');

-- 4) Orders + OrderDetails
-- created_at is set within the current month using CURDATE() - INTERVAL ...

INSERT INTO orders(id, user_id, total_price, status, created_at) VALUES
  (1, 2, 39000000, 'DELIVERED', DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
  (2, 3, 37000000, 'SHIPPING',  DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
  (3, 2, 19000000, 'PENDING',    DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
  (4, 3, 18000000, 'CANCELLED',  DATE_SUB(CURDATE(), INTERVAL 8 DAY));

INSERT INTO order_details(order_id, product_id, quantity, price) VALUES
  -- Order 1 (DELIVERED): 1x iPhone 13 128GB + 2x Samsung S21 128GB
  (1, 1, 1, 15000000),
  (1, 4, 2, 12000000),
  -- Order 2 (SHIPPING): 1x iPhone 14 128GB + 1x Samsung S22 256GB
  (2, 3, 1, 20000000),
  (2, 5, 1, 17000000),
  -- Order 3 (PENDING): 2x Samsung A54 128GB
  (3, 6, 2, 9500000),
  -- Order 4 (CANCELLED): 1x iPhone 13 256GB
  (4, 2, 1, 18000000);

