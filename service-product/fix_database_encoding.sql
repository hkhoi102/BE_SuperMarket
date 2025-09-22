-- Fix Database Encoding cho tiếng Việt
-- Chạy script này trong MySQL để khắc phục lỗi encoding

-- 1. Tạo lại database với encoding đúng
DROP DATABASE IF EXISTS product_db;
CREATE DATABASE product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. Sử dụng database
USE product_db;

-- 3. Kiểm tra encoding
SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM INFORMATION_SCHEMA.SCHEMATA
WHERE SCHEMA_NAME = 'product_db';

-- 4. Set encoding cho session hiện tại
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET collation_connection = 'utf8mb4_unicode_ci';

-- 5. Kiểm tra encoding
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';

-- 6. Tạo bảng với encoding đúng (nếu cần tạo thủ công)
-- Bảng này sẽ được tạo tự động bởi JPA, nhưng nếu cần:

CREATE TABLE IF NOT EXISTS product_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    created_at DATETIME NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    created_at DATETIME NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    UNIQUE KEY uk_unit_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    image_url VARCHAR(500),
    expiration_date DATE,
    category_id BIGINT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES product_categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Kiểm tra bảng đã tạo
SHOW TABLES;
SHOW CREATE TABLE product_categories;
SHOW CREATE TABLE units;
SHOW CREATE TABLE products;

-- 8. Test insert tiếng Việt
INSERT INTO product_categories (name, description, created_at, active) VALUES
('Đồ uống', 'Các loại đồ uống giải khát', NOW(), true),
('Đồ ăn vặt', 'Các loại đồ ăn vặt, snack', NOW(), true);

INSERT INTO units (name, description, created_at, active) VALUES
('Lon', 'Đơn vị lon (330ml)', NOW(), true),
('Chai', 'Đơn vị chai (500ml)', NOW(), true);

-- 9. Kiểm tra dữ liệu đã insert
SELECT * FROM product_categories;
SELECT * FROM units;
