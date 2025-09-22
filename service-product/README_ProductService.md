# Product Service - Smart Retail Backend

## Tổng quan
Product Service là một microservice quản lý sản phẩm, danh mục, đơn vị tính và giá cả trong hệ thống Smart Retail.

## Cấu hình
- **Port**: 8084
- **Database**: MySQL (product_db)
- **Service Discovery**: Eureka Client
- **Framework**: Spring Boot 3.5.4 + Spring Data JPA

## API Endpoints

### 1. Quản lý Sản phẩm (Products)

#### Tạo sản phẩm với ảnh
```
POST /api/products/with-image
Content-Type: multipart/form-data

{
  "name": "Coca Cola",
  "description": "Nước ngọt Coca Cola",
  "categoryId": 1,
  "expirationDate": "2024-12-31",
  "initialPrice": "15000",
  "defaultUnitId": 1,
  "image": [File ảnh]
}
```

#### Cập nhật ảnh sản phẩm
```
PUT /api/products/{id}/image
Content-Type: multipart/form-data

{
  "image": [File ảnh mới]
}
```

#### Tạo sản phẩm mới
```
POST /api/products
Content-Type: application/json

{
  "name": "Coca Cola",
  "description": "Nước ngọt Coca Cola",
  "imageUrl": "https://example.com/coca-cola.jpg",
  "expirationDate": "2024-12-31",
  "categoryId": 1
}
```

#### Lấy danh sách sản phẩm
```
GET /api/products?page=0&size=10&name=coca&categoryId=1
```

#### Xem chi tiết sản phẩm
```
GET /api/products/{id}
```

#### Cập nhật sản phẩm
```
PUT /api/products/{id}
Content-Type: application/json

{
  "name": "Coca Cola Zero",
  "description": "Nước ngọt Coca Cola không đường",
  "imageUrl": "https://example.com/coca-cola-zero.jpg",
  "expirationDate": "2024-12-31",
  "categoryId": 1
}
```

#### Xóa sản phẩm (soft delete)
```
DELETE /api/products/{id}
```

#### Tìm kiếm sản phẩm
```
GET /api/products/search?q=coca
```

#### Lấy sản phẩm theo danh mục
```
GET /api/products/category/{categoryId}
```

### 2. Quản lý Danh mục (Categories)

#### Tạo danh mục mới
```
POST /api/categories
Content-Type: application/json

{
  "name": "Đồ uống",
  "description": "Các loại đồ uống giải khát"
}
```

#### Lấy danh sách danh mục
```
GET /api/categories
```

#### Xem chi tiết danh mục
```
GET /api/categories/{id}
```

#### Cập nhật danh mục
```
PUT /api/categories/{id}
Content-Type: application/json

{
  "name": "Đồ uống giải khát",
  "description": "Các loại đồ uống giải khát đa dạng"
}
```

#### Xóa danh mục (soft delete)
```
DELETE /api/categories/{id}
```

### 3. Quản lý Đơn vị tính (Units)

#### Tạo đơn vị tính mới
```
POST /api/uoms
Content-Type: application/json

{
  "name": "Lon",
  "description": "Đơn vị lon (330ml)"
}
```

#### Lấy danh sách đơn vị tính
```
GET /api/uoms
```

#### Xem chi tiết đơn vị tính
```
GET /api/uoms/{id}
```

#### Cập nhật đơn vị tính
```
PUT /api/uoms/{id}
Content-Type: application/json

{
  "name": "Lon nhỏ",
  "description": "Đơn vị lon nhỏ (250ml)"
}
```

#### Xóa đơn vị tính (soft delete)
```
DELETE /api/uoms/{id}
```

### 4. Quản lý Ảnh sản phẩm (Images)

#### Upload ảnh đơn lẻ
```
POST /api/images/upload
Content-Type: multipart/form-data

{
  "file": [File ảnh]
}
```

#### Upload ảnh cho sản phẩm cụ thể
```
POST /api/images/products/{productId}/upload
Content-Type: multipart/form-data

{
  "file": [File ảnh]
}
```

#### Upload nhiều ảnh
```
POST /api/images/upload/multiple
Content-Type: multipart/form-data

{
  "files": [File ảnh 1, File ảnh 2, ...]
}
```

#### Xóa ảnh
```
DELETE /api/images/{imagePath}
```

#### Lấy thông tin ảnh
```
GET /api/images/{imagePath}
```

### 5. Quản lý Giá sản phẩm (Prices)

#### Thêm giá mới
```
POST /api/products/{productId}/prices
Content-Type: application/json

{
  "productUnitId": 1,
  "price": 15000,
  "timeStart": "2024-01-01T00:00:00",
  "timeEnd": "2024-12-31T23:59:59"
}
```

#### Lịch sử giá sản phẩm
```
GET /api/products/{productId}/prices
```

#### Giá hiện tại
```
GET /api/products/{productId}/prices/current?productUnitId=1
```

#### Cập nhật giá
```
PUT /api/products/{productId}/prices/{priceId}
Content-Type: application/json

{
  "price": 16000,
  "timeStart": "2024-01-01T00:00:00",
  "timeEnd": "2024-12-31T23:59:59"
}
```

#### Xóa giá
```
DELETE /api/products/{productId}/prices/{priceId}
```

#### Giá theo đơn vị sản phẩm
```
GET /api/products/{productId}/prices/units/{unitId}?productUnitId=1
```

## Cấu trúc Database

### Bảng chính:
- `product_categories` - Danh mục sản phẩm
- `products` - Sản phẩm
- `units` - Đơn vị tính
- `product_units` - Liên kết sản phẩm - đơn vị
- `price_lists` - Bảng giá

### Quan hệ:
- Product → ProductCategory (Many-to-One)
- Product → ProductUnit (One-to-Many)
- ProductUnit → Unit (Many-to-One)
- ProductUnit → PriceList (One-to-Many)

## Khởi động Service

1. **Đảm bảo MySQL đang chạy** và có database `product_db`
2. **Đảm bảo Eureka Server đang chạy** tại port 8761
3. **Chạy service**:
   ```bash
   cd service-product
   mvn spring-boot:run
   ```

## Dữ liệu mẫu

Service sẽ tự động tạo dữ liệu mẫu khi khởi động lần đầu:

### Danh mục:
- Đồ uống
- Đồ ăn vặt
- Sữa và sản phẩm từ sữa
- Hàng gia dụng

### Đơn vị tính:
- Lon (330ml)
- Chai (500ml)
- Thùng (24 lon)
- Gói
- Hộp

## Response Format

Tất cả API đều trả về response theo format chuẩn:

```json
{
  "success": true,
  "message": "Thông báo",
  "data": {...},
  "total": 10,
  "totalElements": 100,
  "totalPages": 10,
  "currentPage": 0,
  "size": 10
}
```

## Error Handling

- **400 Bad Request**: Lỗi validation hoặc business logic
- **404 Not Found**: Không tìm thấy resource
- **500 Internal Server Error**: Lỗi hệ thống

## Testing với Postman

1. **Base URL**: `http://localhost:8084`
2. **Headers**:
   - `Content-Type: application/json` (cho API thông thường)
   - `Content-Type: multipart/form-data` (cho API upload ảnh)
3. **Test các API theo thứ tự**:
   - Tạo danh mục trước
   - Tạo đơn vị tính
   - Tạo sản phẩm (có thể với ảnh)
   - Upload và quản lý ảnh
   - Quản lý giá

### Test Upload Ảnh
- Sử dụng `form-data` thay vì `raw JSON`
- Chọn file ảnh từ máy tính
- Kiểm tra response có chứa đường dẫn ảnh không

## Lưu ý

- Tất cả delete operations đều là soft delete (chỉ set active = false)
- Sản phẩm phải thuộc về một danh mục
- Giá được quản lý theo thời gian (timeStart, timeEnd)
- Hỗ trợ pagination cho danh sách sản phẩm
- **Hỗ trợ upload và quản lý ảnh sản phẩm** với validation đầy đủ
- **Tự động xóa ảnh cũ** khi cập nhật ảnh mới
- **Lưu trữ ảnh theo cấu trúc thư mục năm/tháng** để dễ quản lý
