# 🖼️ Test API Images thông qua API Gateway

## 📋 Tổng quan

API Gateway đã được cấu hình để forward tất cả request đến `/api/images/**` về Product Service. Bây giờ bạn có thể test các API images thông qua API Gateway thay vì trực tiếp từ Product Service.

## 🔧 Cấu hình đã thêm

### **1. Route mới trong API Gateway:**
```properties
# Image Service Routes
spring.cloud.gateway.routes[6].id=product-service-images
spring.cloud.gateway.routes[6].uri=lb://service-product
spring.cloud.gateway.routes[6].predicates[0]=Path=/api/images/**
```

### **2. Cấu hình file upload:**
```properties
# File Upload Configuration for Gateway
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## 🌐 URLs mới để test

### **Thay vì sử dụng:**
- `http://localhost:8084/api/images/...`

### **Bây giờ sử dụng:**
- `http://localhost:8085/api/images/...`

## 🧪 Test với Postman

### **1. Cập nhật Environment trong Postman:**

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| `gateway_url` | `http://localhost:8085` | `http://localhost:8085` |
| `product_service_url` | `http://localhost:8084` | `http://localhost:8084` |

### **2. Test các API Images:**

#### **2.1. Upload ảnh đơn lẻ**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/upload`
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):
  - Key: `file`, Type: `File`, Value: [Chọn file ảnh]

#### **2.2. Upload ảnh cho sản phẩm**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/products/{{product_id}}/upload`
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):
  - Key: `file`, Type: `File`, Value: [Chọn file ảnh]

#### **2.3. Upload nhiều ảnh**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/upload/multiple`
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):
  - Key: `files`, Type: `File`, Value: [Chọn file ảnh 1]
  - Key: `files`, Type: `File`, Value: [Chọn file ảnh 2]
  - Key: `files`, Type: `File`, Value: [Chọn file ảnh 3]

#### **2.4. Xóa ảnh**
- **Method**: `DELETE`
- **URL**: `{{gateway_url}}/api/images/{{image_path}}`

#### **2.5. Lấy thông tin ảnh**
- **Method**: `GET`
- **URL**: `{{gateway_url}}/api/images/{{image_path}}`

## 🔄 Luồng hoạt động

```
Client (Postman)
    ↓
API Gateway (localhost:8085)
    ↓
Route: /api/images/** → lb://service-product
    ↓
Product Service (localhost:8084)
    ↓
ImageController
    ↓
ImageService
    ↓
File System (uploads/images/)
```

## ✅ Lợi ích của việc sử dụng API Gateway

### **1. Centralized Access:**
- Tất cả API đều truy cập qua một endpoint duy nhất
- Không cần nhớ port của từng service

### **2. Load Balancing:**
- Tự động phân phối request nếu có nhiều instance của Product Service
- Sử dụng `lb://service-product` để load balance

### **3. Service Discovery:**
- Tự động tìm service thông qua Eureka
- Không cần hardcode IP/port

### **4. CORS Management:**
- CORS được xử lý tập trung tại Gateway
- Dễ dàng cấu hình cho tất cả service

## 🚨 Troubleshooting

### **1. "Service Unavailable" hoặc "Connection refused":**
- **Nguyên nhân**: Product Service chưa chạy hoặc chưa đăng ký với Eureka
- **Giải pháp**:
  1. Kiểm tra Product Service có đang chạy không
  2. Kiểm tra Eureka Server có hoạt động không
  3. Restart Product Service

### **2. "File upload failed":**
- **Nguyên nhân**: Cấu hình multipart không đúng
- **Giải pháp**:
  1. Kiểm tra cấu hình multipart trong API Gateway
  2. Đảm bảo file size < 10MB
  3. Kiểm tra quyền thư mục uploads

### **3. "Route not found":**
- **Nguyên nhân**: Route chưa được cấu hình đúng
- **Giải pháp**:
  1. Kiểm tra application.properties của API Gateway
  2. Restart API Gateway
  3. Kiểm tra log để debug

## 📊 Monitoring và Debug

### **1. Kiểm tra routes:**
```bash
# Truy cập actuator endpoint
GET http://localhost:8085/actuator/gateway/routes
```

### **2. Kiểm tra health:**
```bash
# Health check của Gateway
GET http://localhost:8085/actuator/health

# Health check của Product Service
GET http://localhost:8085/actuator/health/service-product
```

### **3. Logs:**
```bash
# API Gateway logs
tail -f api-gateway/logs/spring.log

# Product Service logs
tail -f service-product/logs/spring.log
```

## 🎯 Test Cases

### **Test Case 1: Upload ảnh qua Gateway**
1. Sử dụng URL: `http://localhost:8085/api/images/upload`
2. Upload file ảnh JPG/PNG
3. Verify response có `success: true`
4. Kiểm tra file đã được lưu trong thư mục uploads

### **Test Case 2: Upload ảnh cho sản phẩm**
1. Sử dụng URL: `http://localhost:8085/api/images/products/1/upload`
2. Upload file ảnh
3. Verify response có `productId: 1`
4. Kiểm tra sản phẩm có ảnh mới

### **Test Case 3: Multiple upload qua Gateway**
1. Sử dụng URL: `http://localhost:8085/api/images/upload/multiple`
2. Upload 3-5 file ảnh
3. Verify response có `totalFiles`, `successCount`
4. Kiểm tra tất cả file đã được lưu

## 🔧 Cấu hình nâng cao

### **1. Thêm timeout cho file upload:**
```properties
# Trong application.properties của API Gateway
spring.cloud.gateway.httpclient.connect-timeout=5000
spring.cloud.gateway.httpclient.response-timeout=30s
```

### **2. Thêm circuit breaker:**
```properties
# Nếu muốn thêm circuit breaker
spring.cloud.gateway.filter.circuit-breaker.enabled=true
```

## 📝 Kết luận

Bây giờ bạn có thể test tất cả API images thông qua API Gateway tại `http://localhost:8085/api/images/**`. Điều này mang lại nhiều lợi ích về quản lý, monitoring và scalability.

**Lưu ý**: Đảm bảo cả API Gateway và Product Service đều đang chạy trước khi test!
