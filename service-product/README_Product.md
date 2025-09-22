# 🚀 Product Service - Hướng dẫn sử dụng API với Postman

## 📋 Mục lục
- [Tổng quan](#-tổng-quan)
- [Chuẩn bị](#-chuẩn-bị)
- [Cấu hình Postman](#-cấu-hình-postman)
- [Test API theo thứ tự](#-test-api-theo-thứ-tự)
- [Chi tiết từng API](#-chi-tiết-từng-api)
- [Troubleshooting](#-troubleshooting)
- [Checklist hoàn thành](#-checklist-hoàn-thành)

---

## 🎯 Tổng quan

Product Service là microservice quản lý sản phẩm, danh mục, đơn vị tính, giá cả và ảnh sản phẩm trong hệ thống Smart Retail.

**Base URL**: `http://localhost:8084`
**Port**: 8084
**Database**: MySQL (product_db)

**🌐 API Gateway**: `http://localhost:8085` (Khuyến nghị sử dụng)

---

## ⚙️ Chuẩn bị

### **1. Khởi động các service:**
```bash
# 1. MySQL - Đảm bảo database product_db đang chạy
# 2. Eureka Server - Chạy tại port 8761
# 3. Product Service - Chạy tại port 8084
cd service-product
mvn spring-boot:run
```

### **2. Cài đặt Postman:**
- Tải và cài đặt Postman từ [postman.com](https://www.postman.com/)
- Tạo workspace mới cho Smart Retail Project

---

## 🔧 Cấu hình Postman

### **1. Tạo Collection:**
1. Click **"New"** → **"Collection"**
2. **Tên**: `Smart Retail - Product Service`
3. **Mô tả**: `API testing cho Product Service`

### **2. Tạo Environment:**
1. Click **"Environments"** → **"New"**
2. **Tên**: `Product Service Local`
3. **Variables**:

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| `base_url` | `http://localhost:8084` | `http://localhost:8084` |
| `gateway_url` | `http://localhost:8085` | `http://localhost:8085` |
| `category_id` | `1` | `1` |
| `unit_id` | `1` | `1` |
| `product_id` | `1` | `1` |
| `image_path` | `2025/01/img_20250101_120000_a1b2c3d4.jpg` | `2025/01/img_20250101_120000_a1b2c3d4.jpg` |

**💡 Khuyến nghị**: Sử dụng `{{gateway_url}}` thay vì `{{base_url}}` để có lợi ích của API Gateway

---

## 🧪 Test API theo thứ tự

### **Thứ tự test bắt buộc:**
1. **Categories** → 2. **Units** → 3. **Products** → 4. **Images** → 5. **Prices**

**Lý do**: Products cần Categories và Units, Images cần Products, Prices cần Products và Units.

---

## 🌐 Sử dụng API Gateway (Khuyến nghị)

### **Lợi ích của API Gateway:**
- ✅ **Centralized Access**: Tất cả API qua một endpoint duy nhất
- ✅ **Load Balancing**: Tự động phân phối request
- ✅ **Service Discovery**: Tự động tìm service qua Eureka
- ✅ **CORS Management**: Xử lý CORS tập trung
- ✅ **Monitoring**: Theo dõi tất cả request

### **URLs để sử dụng:**
- **API Gateway**: `http://localhost:8085` (Port 8085)
- **Product Service trực tiếp**: `http://localhost:8084` (Port 8084)

### **Cách sử dụng:**
- Thay `{{base_url}}` bằng `{{gateway_url}}` trong Postman
- Ví dụ: `{{gateway_url}}/api/images/upload` thay vì `{{base_url}}/api/images/upload`

---

## 📚 Chi tiết từng API
 GET /api/products/warehouse/{id} lấy danh sách sản phẩm theo kho
### **1. 🏷️ Quản lý Danh mục (Categories)**

#### **1.1. Tạo danh mục mới**
- **Method**: `POST`
- **URL**: `{{base_url}}/api/categories`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Đồ uống",
  "description": "Các loại đồ uống giải khát"
}
```

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Category created successfully",
  "data": {
    "id": 1,
    "name": "Đồ uống",
    "description": "Các loại đồ uống giải khát",
    "active": true
  }
}
```

**Lưu ý**: Ghi nhớ `id` của category để sử dụng cho các API tiếp theo.

#### **1.2. Lấy danh sách danh mục**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/categories`
- **Headers**: Không cần

**Response mong đợi:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Đồ uống",
      "description": "Các loại đồ uống giải khát",
      "active": true
    }
  ],
  "total": 1
}
```

#### **1.3. Xem chi tiết danh mục**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/categories/{{category_id}}`
- **Headers**: Không cần

#### **1.4. Cập nhật danh mục**
- **Method**: `PUT`
- **URL**: `{{base_url}}/api/categories/{{category_id}}`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Đồ uống giải khát",
  "description": "Các loại đồ uống giải khát đa dạng"
}
```

#### **1.5. Xóa danh mục (soft delete)**
- **Method**: `DELETE`
- **URL**: `{{base_url}}/api/categories/{{category_id}}`
- **Headers**: Không cần

---

### **2. 📏 Quản lý Đơn vị tính (Units)**

#### **2.1. Tạo đơn vị tính mới**
- **Method**: `POST`
- **URL**: `{{base_url}}/api/uoms`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Lon",
  "description": "Đơn vị lon (330ml)"
}
```

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Unit created successfully",
  "data": {
    "id": 1,
    "name": "Lon",
    "description": "Đơn vị lon (330ml)",
    "active": true
  }
}
```

**Lưu ý**: Ghi nhớ `id` của unit để sử dụng cho các API tiếp theo.

#### **2.2. Lấy danh sách đơn vị tính**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/uoms`
- **Headers**: Không cần

#### **2.3. Xem chi tiết đơn vị tính**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/uoms/{{unit_id}}`
- **Headers**: Không cần

#### **2.4. Cập nhật đơn vị tính**
- **Method**: `PUT`
- **URL**: `{{base_url}}/api/uoms/{{unit_id}}`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Lon nhỏ",
  "description": "Đơn vị lon nhỏ (250ml)"
}
```

#### **2.5. Xóa đơn vị tính (soft delete)**
- **Method**: `DELETE`
- **URL**: `{{base_url}}/api/uoms/{{unit_id}}`
- **Headers**: Không cần

---

### **3. 🛍️ Quản lý Sản phẩm (Products)**

#### **3.1. Tạo sản phẩm mới (không ảnh)**
- **Method**: `POST`
- **URL**: `{{base_url}}/api/products`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Coca Cola",
  "description": "Nước ngọt Coca Cola",
  "imageUrl": "https://example.com/coca-cola.jpg",
  "expirationDate": "2024-12-31",
  "categoryId": 1,
  "initialPrice": "15000",
  "defaultUnitId": 1
}
```

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt Coca Cola",
    "imageUrl": "https://example.com/coca-cola.jpg",
    "categoryId": 1,
    "categoryName": "Đồ uống",
    "active": true,
    "productUnits": [...]
  }
}
```

#### **3.2. Tạo sản phẩm với ảnh (Quan trọng!)**
- **Method**: `POST`
- **URL**: `{{base_url}}/api/products/with-image`
- **Headers**: `Content-Type: multipart/form-data` (Postman tự động set)
- **Body** (form-data):

| Key | Type | Value | Description |
|-----|------|-------|-------------|
| `name` | Text | `Coca Cola` | Tên sản phẩm |
| `description` | Text | `Nước ngọt Coca Cola` | Mô tả sản phẩm |
| `categoryId` | Text | `1` | ID danh mục |
| `expirationDate` | Text | `2024-12-31` | Hạn sử dụng |
| `initialPrice` | Text | `15000` | Giá ban đầu |
| `defaultUnitId` | Text | `1` | ID đơn vị mặc định |
| `image` | File | [Chọn file] | File ảnh sản phẩm |

**Cách thêm file trong Postman:**
1. Trong Body, chọn `form-data`
2. Ở cột Key, gõ `image`
3. Ở cột Type, chọn `File`
4. Ở cột Value, click "Select Files" và chọn file ảnh

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Sản phẩm đã được tạo thành công với ảnh",
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt Coca Cola",
    "imageUrl": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "categoryId": 1,
    "categoryName": "Đồ uống",
    "active": true,
    "productUnits": [...]
  }
}
```

**Lưu ý**: Ghi nhớ `id` của product và `imageUrl` để test các API tiếp theo.

#### **3.3. Lấy danh sách sản phẩm**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products?page=0&size=10&name=coca&categoryId=1`
- **Headers**: Không cần

**Parameters:**
- `page`: Số trang (mặc định: 0)
- `size`: Kích thước trang (mặc định: 10)
- `name`: Tìm kiếm theo tên (tùy chọn)
- `categoryId`: Lọc theo danh mục (tùy chọn)

**Response mong đợi:**
```json
{
  "success": true,
  "data": [...],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0,
  "size": 10
}
```

#### **3.4. Xem chi tiết sản phẩm**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/{{product_id}}`
- **Headers**: Không cần

**Response mong đợi:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt Coca Cola",
    "imageUrl": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "categoryId": 1,
    "categoryName": "Đồ uống",
    "active": true,
    "productUnits": [
      {
        "id": 1,
        "unitId": 1,
        "unitName": "Lon",
        "unitDescription": "Đơn vị lon (330ml)",
        "conversionRate": 1,
        "currentPrice": 15000,
        "isDefault": true
      }
    ]
  }
}
```

#### **3.5. Cập nhật sản phẩm**
- **Method**: `PUT`
- **URL**: `{{base_url}}/api/products/{{product_id}}`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Coca Cola Zero",
  "description": "Nước ngọt Coca Cola không đường",
  "imageUrl": "https://example.com/coca-cola-zero.jpg",
  "expirationDate": "2024-12-31",
  "categoryId": 1
}
```

#### **3.6. Cập nhật ảnh sản phẩm**
- **Method**: `PUT`
- **URL**: `{{base_url}}/api/products/{{product_id}}/image`
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):

| Key | Type | Value |
|-----|------|-------|
| `image` | File | [Chọn file ảnh mới] |

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Ảnh sản phẩm đã được cập nhật thành công",
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "imageUrl": "2025/01/img_20250101_150000_m3n4o5p6.jpg",
    ...
  }
}
```

#### **3.7. Xóa sản phẩm (soft delete)**
- **Method**: `DELETE`
- **URL**: `{{base_url}}/api/products/{{product_id}}`
- **Headers**: Không cần

#### **3.8. Tìm kiếm sản phẩm**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/search?q=coca`
- **Headers**: Không cần

**Parameters:**
- `q`: Từ khóa tìm kiếm (bắt buộc)

#### **3.9. Lấy sản phẩm theo danh mục**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/category/{{category_id}}`
- **Headers**: Không cần

---

### **4. 🖼️ Quản lý Ảnh sản phẩm (Images)**

#### **4.1. Upload ảnh đơn lẻ**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/upload` (Khuyến nghị)
- **URL**: `{{base_url}}/api/images/upload` (Trực tiếp)
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):

| Key | Type | Value |
|-----|------|-------|
| `file` | File | [Chọn file ảnh] |

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Ảnh đã được upload thành công",
  "data": {
    "id": null,
    "imageUrl": "2025/01/img_20250101_130000_e5f6g7h8.jpg",
    "originalFilename": "product.jpg",
    "fileSize": "2.5 MB",
    "contentType": "image/jpeg",
    "uploadedAt": "2025-01-01T13:00:00",
    "isPrimary": false
  }
}
```

#### **4.2. Upload ảnh cho sản phẩm cụ thể**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/products/{{product_id}}/upload` (Khuyến nghị)
- **URL**: `{{base_url}}/api/images/products/{{product_id}}/upload` (Trực tiếp)
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):

| Key | Type | Value |
|-----|------|-------|
| `file` | File | [Chọn file ảnh] |

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Ảnh đã được upload thành công cho sản phẩm ID: 1",
  "data": {...},
  "productId": 1
}
```

#### **4.3. Upload nhiều ảnh cùng lúc**
- **Method**: `POST`
- **URL**: `{{gateway_url}}/api/images/upload/multiple` (Khuyến nghị)
- **URL**: `{{base_url}}/api/images/upload/multiple` (Trực tiếp)
- **Headers**: `Content-Type: multipart/form-data`
- **Body** (form-data):

| Key | Type | Value |
|-----|------|-------|
| `files` | File | [Chọn file ảnh 1] |
| `files` | File | [Chọn file ảnh 2] |
| `files` | File | [Chọn file ảnh 3] |

**Cách thêm nhiều file:**
1. Click **"Key"** → gõ `files`
2. Chọn **Type**: `File`
3. Click **"Select Files"** → chọn file đầu tiên
4. **Click dấu "+"** để thêm field mới
5. Lặp lại với tên key `files` cho các file còn lại

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Upload 3 ảnh thành công",
  "totalFiles": 3,
  "successCount": 3,
  "errorCount": 0,
  "data": [...]
}
```

#### **4.4. Xóa ảnh**
- **Method**: `DELETE`
- **URL**: `{{gateway_url}}/api/images/{{image_path}}` (Khuyến nghị)
- **URL**: `{{base_url}}/api/images/{{image_path}}` (Trực tiếp)
- **Headers**: Không cần

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Ảnh đã được xóa thành công"
}
```

#### **4.5. Lấy thông tin ảnh**
- **Method**: `GET`
- **URL**: `{{gateway_url}}/api/images/{{image_path}}` (Khuyến nghị)
- **URL**: `{{base_url}}/api/images/{{image_path}}` (Trực tiếp)
- **Headers**: Không cần

**Response mong đợi:**
```json
{
  "success": true,
  "data": {
    "imagePath": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "fullPath": "uploads/images/2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "exists": true
  }
}
```

---

### **5. 💰 Quản lý Giá sản phẩm (Prices)**

#### **5.1. Thêm giá mới**
- **Method**: `POST`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "productUnitId": 1,
  "price": 15000,
  "timeStart": "2024-01-01T00:00:00",
  "timeEnd": "2024-12-31T23:59:59"
}
```

**Response mong đợi:**
```json
{
  "success": true,
  "message": "Price added successfully",
  "data": {
    "id": 1,
    "productUnitId": 1,
    "price": 15000,
    "timeStart": "2024-01-01T00:00:00",
    "timeEnd": "2024-12-31T23:59:59",
    "active": true
  }
}
```

#### **5.2. Lịch sử giá sản phẩm**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices`
- **Headers**: Không cần

#### **5.3. Giá hiện tại**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices/current?productUnitId=1`
- **Headers**: Không cần

**Parameters:**
- `productUnitId`: ID của product unit (bắt buộc)

#### **5.4. Cập nhật giá**
- **Method**: `PUT`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices/{priceId}`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "price": 16000,
  "timeStart": "2024-01-01T00:00:00",
  "timeEnd": "2024-12-31T23:59:59"
}
```

#### **5.5. Xóa giá**
- **Method**: `DELETE`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices/{priceId}`
- **Headers**: Không cần

#### **5.6. Giá theo đơn vị sản phẩm**
- **Method**: `GET`
- **URL**: `{{base_url}}/api/products/{{product_id}}/prices/units/{{unit_id}}?productUnitId=1`
- **Headers**: Không cần

---

## 🧪 Test Cases và Scenarios

### **Scenario 1: Tạo sản phẩm hoàn chỉnh**
```mermaid
graph LR
    A[Tạo Category] --> B[Tạo Unit]
    B --> C[Tạo Product với ảnh]
    C --> D[Thêm giá]
    D --> E[Thêm ảnh chi tiết]
```

### **Scenario 2: Quản lý album ảnh**
```mermaid
graph LR
    A[Upload ảnh chính] --> B[Upload ảnh chi tiết]
    B --> C[Upload ảnh bổ sung]
    C --> D[Quản lý album]
```

### **Scenario 3: Import hàng loạt**
```mermaid
graph LR
    A[Upload nhiều ảnh] --> B[Parse thông tin]
    B --> C[Tạo sản phẩm]
    C --> D[Gán ảnh tương ứng]
```

---

## 🚨 Troubleshooting

### **Lỗi thường gặp và cách khắc phục:**

#### **1. "Category not found":**
- **Nguyên nhân**: Chưa tạo category
- **Giải pháp**: Quay lại bước 1 tạo category trước

#### **2. "Unit not found":**
- **Nguyên nhân**: Chưa tạo unit
- **Giải pháp**: Quay lại bước 2 tạo unit trước

#### **3. "Product not found":**
- **Nguyên nhân**: `product_id` không đúng
- **Giải pháp**: Kiểm tra ID sản phẩm từ bước 3

#### **4. "File ảnh không được để trống":**
- **Nguyên nhân**: Chưa chọn file trong form-data
- **Giải pháp**: Đảm bảo field `file` hoặc `image` có chọn file

#### **5. "Kích thước file quá lớn":**
- **Nguyên nhân**: File > 5MB
- **Giải pháp**: Chọn file nhỏ hơn hoặc nén file

#### **6. "Loại file không được hỗ trợ":**
- **Nguyên nhân**: File không phải JPG, PNG, GIF, WEBP
- **Giải pháp**: Chọn file ảnh đúng định dạng

#### **7. "Product with name already exists in this category":**
- **Nguyên nhân**: Tên sản phẩm trùng trong cùng category
- **Giải pháp**: Đổi tên sản phẩm hoặc chọn category khác

#### **8. "API Gateway không hoạt động":**
- **Nguyên nhân**: API Gateway chưa chạy hoặc cấu hình sai
- **Giải pháp**:
  1. Kiểm tra API Gateway có đang chạy tại port 8085 không
  2. Kiểm tra cấu hình routes trong application.properties
  3. Restart API Gateway

#### **9. "Route not found khi gọi qua Gateway":**
- **Nguyên nhân**: Route chưa được cấu hình đúng
- **Giải pháp**:
  1. Kiểm tra route `/api/images/**` đã được thêm vào Gateway
  2. Verify Product Service đã đăng ký với Eureka
  3. Kiểm tra log của API Gateway

---

## 📁 Kiểm tra thư mục Uploads

### **Sau khi test xong, kiểm tra cấu trúc thư mục:**

```
service-product/
└── uploads/
    └── images/
        └── 2025/
            └── 01/
                ├── img_20250101_120000_a1b2c3d4.jpg  (ảnh đầu tiên)
                ├── img_20250101_130000_e5f6g7h8.jpg  (upload riêng)
                ├── img_20250101_140000_i9j0k1l2.png  (upload cho product)
                ├── img_20250101_150000_m3n4o5p6.jpg  (cập nhật ảnh)
                ├── img_20250101_160000_q7r8s9t0.jpg  (multiple upload)
                ├── img_20250101_160001_u1v2w3x4.png  (multiple upload)
                └── img_20250101_160002_y5z6a7b8.gif  (multiple upload)
```

---

## ✅ Checklist hoàn thành

### **Categories:**
- [ ] Tạo category thành công
- [ ] Lấy danh sách categories
- [ ] Xem chi tiết category
- [ ] Cập nhật category
- [ ] Xóa category (soft delete)

### **Units:**
- [ ] Tạo unit thành công
- [ ] Lấy danh sách units
- [ ] Xem chi tiết unit
- [ ] Cập nhật unit
- [ ] Xóa unit (soft delete)

### **Products:**
- [ ] Tạo sản phẩm không ảnh
- [ ] Tạo sản phẩm với ảnh
- [ ] Lấy danh sách sản phẩm
- [ ] Xem chi tiết sản phẩm
- [ ] Cập nhật sản phẩm
- [ ] Cập nhật ảnh sản phẩm
- [ ] Tìm kiếm sản phẩm
- [ ] Lấy sản phẩm theo category
- [ ] Xóa sản phẩm (soft delete)

### **Images:**
- [ ] Upload ảnh đơn lẻ
- [ ] Upload ảnh cho sản phẩm
- [ ] Upload nhiều ảnh
- [ ] Xóa ảnh
- [ ] Lấy thông tin ảnh

### **Prices:**
- [ ] Thêm giá mới
- [ ] Lấy lịch sử giá
- [ ] Lấy giá hiện tại
- [ ] Cập nhật giá
- [ ] Xóa giá
- [ ] Lấy giá theo đơn vị

### **Kiểm tra cuối:**
- [ ] Tất cả API trả về `success: true`
- [ ] Thư mục uploads có đầy đủ file
- [ ] Database có dữ liệu đầy đủ
- [ ] Ảnh cũ đã bị xóa khi cập nhật
- [ ] Cấu trúc thư mục đúng format

---

## 🎉 Kết quả mong đợi

Sau khi hoàn thành tất cả các bước, bạn sẽ có:

- ✅ **1 category** "Đồ uống"
- ✅ **1 unit** "Lon"
- ✅ **1 product** "Coca Cola" với ảnh
- ✅ **Nhiều file ảnh** được upload thành công
- ✅ **Cấu trúc thư mục** uploads/images/2025/01/ với các file ảnh
- ✅ **Hệ thống giá** hoạt động đầy đủ
- ✅ **Tất cả API** hoạt động chính xác

---

## 📞 Hỗ trợ

Nếu gặp vấn đề trong quá trình test:

1. **Kiểm tra log** của Product Service
2. **Verify cấu hình** trong application.properties
3. **Kiểm tra database** có kết nối thành công
4. **Restart service** nếu cần thiết
5. **Kiểm tra quyền** thư mục uploads

---

## 🚀 Kết luận

Product Service đã có đầy đủ chức năng để quản lý sản phẩm, danh mục, đơn vị, giá cả và ảnh một cách chuyên nghiệp. Các API được thiết kế theo chuẩn RESTful với error handling đầy đủ và response format nhất quán.

**Chúc bạn test thành công! 🎯**
