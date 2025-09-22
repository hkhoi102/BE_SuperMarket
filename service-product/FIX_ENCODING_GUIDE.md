# 🔧 Hướng dẫn khắc phục lỗi Encoding tiếng Việt

## ❌ **Lỗi hiện tại:**
```
org.springframework.dao.DataIntegrityViolationException:
could not execute statement [Data truncation: Incorrect string value: '\xE1\xBA\xA1i \xC4...'
for column `product_db`.`product_categories`.`description` at row 1]
```

## ✅ **Nguyên nhân:**
- Database MySQL không hỗ trợ encoding tiếng Việt (UTF-8)
- Cần sử dụng `utf8mb4` thay vì `utf8` để hỗ trợ đầy đủ Unicode

## 🚀 **Cách khắc phục:**

### **Bước 1: Dừng Product Service**
```bash
# Dừng service nếu đang chạy
# Ctrl+C trong terminal chạy service
```

### **Bước 2: Chạy SQL Script**
1. **Mở MySQL Workbench** hoặc **MySQL Command Line**
2. **Chạy script**: `fix_database_encoding.sql`
3. **Hoặc chạy từng lệnh**:

```sql
-- Tạo lại database với encoding đúng
DROP DATABASE IF EXISTS product_db;
CREATE DATABASE product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Sử dụng database
USE product_db;

-- Set encoding cho session
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET collation_connection = 'utf8mb4_unicode_ci';
```

### **Bước 3: Kiểm tra encoding**
```sql
-- Kiểm tra database encoding
SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM INFORMATION_SCHEMA.SCHEMATA
WHERE SCHEMA_NAME = 'product_db';

-- Kiểm tra session encoding
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';
```

**Kết quả mong đợi:**
```
DEFAULT_CHARACTER_SET_NAME: utf8mb4
DEFAULT_COLLATION_NAME: utf8mb4_unicode_ci
```

### **Bước 4: Restart Product Service**
```bash
cd service-product
mvn spring-boot:run
```

### **Bước 5: Kiểm tra logs**
- Xem console output
- Tìm dòng: `✅ Sample categories created successfully!`
- Tìm dòng: `✅ Sample units created successfully!`

## 🧪 **Test sau khi khắc phục:**

### **1. Test trực tiếp Product Service:**
```bash
curl http://localhost:8084/api/product/health
curl http://localhost:8084/api/categories
curl http://localhost:8084/api/uoms
```

### **2. Test qua API Gateway:**
```bash
curl http://localhost:8085/api/product/health
curl http://localhost:8085/api/categories
curl http://localhost:8085/api/uoms
```

### **3. Test tạo Category với tiếng Việt:**
```bash
curl -X POST http://localhost:8085/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Đồ uống giải khát",
    "description": "Các loại đồ uống giải khát đa dạng"
  }'
```

## 🔍 **Kiểm tra Database:**

### **1. Kiểm tra bảng đã tạo:**
```sql
USE product_db;
SHOW TABLES;
```

### **2. Kiểm tra cấu trúc bảng:**
```sql
SHOW CREATE TABLE product_categories;
SHOW CREATE TABLE units;
SHOW CREATE TABLE products;
```

### **3. Kiểm tra dữ liệu:**
```sql
SELECT * FROM product_categories;
SELECT * FROM units;
```

## ⚠️ **Lưu ý quan trọng:**

1. **Encoding**: Luôn sử dụng `utf8mb4` cho tiếng Việt
2. **Collation**: Sử dụng `utf8mb4_unicode_ci` để so sánh chuỗi chính xác
3. **Connection String**: Đã cập nhật trong `application.properties`
4. **Model Classes**: Đã cập nhật với `columnDefinition` đúng
5. **DataInitializer**: Đã thêm try-catch để xử lý lỗi

## 🚨 **Nếu vẫn gặp lỗi:**

### **1. Kiểm tra MySQL version:**
```sql
SELECT VERSION();
```

### **2. Kiểm tra MySQL configuration:**
```sql
SHOW VARIABLES LIKE 'character_set_database';
SHOW VARIABLES LIKE 'collation_database';
```

### **3. Restart MySQL service:**
```bash
# Windows
net stop mysql
net start mysql

# Linux/Mac
sudo systemctl restart mysql
```

### **4. Kiểm tra firewall:**
- Đảm bảo port 3306 (MySQL) được mở
- Đảm bảo port 8084 (Product Service) được mở

## 📞 **Hỗ trợ:**
Nếu vẫn gặp vấn đề, hãy:
1. Kiểm tra logs của Product Service
2. Kiểm tra logs của MySQL
3. Chụp màn hình lỗi cụ thể
4. Gửi thông tin để được hỗ trợ thêm

---

**🎯 Mục tiêu:** Product Service hoạt động bình thường với tiếng Việt!
