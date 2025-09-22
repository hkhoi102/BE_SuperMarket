# Hướng dẫn Upload Ảnh Sản phẩm - Product Service

## Tổng quan
Product Service đã được cập nhật để hỗ trợ upload và quản lý ảnh sản phẩm. Hệ thống sẽ tự động lưu trữ ảnh theo cấu trúc thư mục năm/tháng và tạo tên file duy nhất.

## Cấu hình Upload

### 1. Cấu hình trong application.properties
```properties
# File Upload Configuration
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
spring.servlet.multipart.enabled=true

# Image Upload Configuration
app.upload.path=uploads/images
app.upload.max-size=5242880
app.upload.allowed-types=image/jpeg,image/png,image/gif,image/webp
```

### 2. Thông số kỹ thuật
- **Kích thước file tối đa**: 5MB
- **Định dạng hỗ trợ**: JPG, JPEG, PNG, GIF, WEBP
- **Thư mục lưu trữ**: `uploads/images/YYYY/MM/`
- **Tên file**: `img_YYYYMMDD_HHMMSS_UUID.ext`

## API Endpoints

### 1. Upload Ảnh Đơn lẻ
```
POST /api/images/upload
Content-Type: multipart/form-data

Parameters:
- file: File ảnh (bắt buộc)

Response:
{
  "success": true,
  "message": "Ảnh đã được upload thành công",
  "data": {
    "id": null,
    "imageUrl": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "originalFilename": "product.jpg",
    "fileSize": "2.5 MB",
    "contentType": "image/jpeg",
    "uploadedAt": "2025-01-01T12:00:00",
    "isPrimary": false
  }
}
```

### 2. Upload Ảnh cho Sản phẩm Cụ thể
```
POST /api/images/products/{productId}/upload
Content-Type: multipart/form-data

Parameters:
- file: File ảnh (bắt buộc)

Response:
{
  "success": true,
  "message": "Ảnh đã được upload thành công cho sản phẩm ID: 1",
  "data": {...},
  "productId": 1
}
```

### 3. Tạo Sản phẩm với Ảnh
```
POST /api/products/with-image
Content-Type: multipart/form-data

Parameters:
- name: Tên sản phẩm (bắt buộc)
- description: Mô tả sản phẩm (bắt buộc)
- categoryId: ID danh mục (bắt buộc)
- expirationDate: Hạn sử dụng (tùy chọn, format: YYYY-MM-DD)
- initialPrice: Giá ban đầu (tùy chọn)
- defaultUnitId: ID đơn vị mặc định (tùy chọn)
- image: File ảnh (tùy chọn)

Response:
{
  "success": true,
  "message": "Sản phẩm đã được tạo thành công với ảnh",
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt Coca Cola",
    "imageUrl": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    ...
  }
}
```

### 4. Cập nhật Ảnh Sản phẩm
```
PUT /api/products/{id}/image
Content-Type: multipart/form-data

Parameters:
- image: File ảnh mới (bắt buộc)

Response:
{
  "success": true,
  "message": "Ảnh sản phẩm đã được cập nhật thành công",
  "data": {...}
}
```

### 5. Upload Nhiều Ảnh
```
POST /api/images/upload/multiple
Content-Type: multipart/form-data

Parameters:
- files: Mảng file ảnh (bắt buộc)

Response:
{
  "success": true,
  "message": "Upload 3 ảnh thành công",
  "totalFiles": 3,
  "successCount": 3,
  "errorCount": 0,
  "data": [...]
}
```

### 6. Xóa Ảnh
```
DELETE /api/images/{imagePath}

Response:
{
  "success": true,
  "message": "Ảnh đã được xóa thành công"
}
```

### 7. Lấy Thông tin Ảnh
```
GET /api/images/{imagePath}

Response:
{
  "success": true,
  "data": {
    "imagePath": "2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "fullPath": "uploads/images/2025/01/img_20250101_120000_a1b2c3d4.jpg",
    "exists": true
  }
}
```

## Cấu trúc Thư mục

```
uploads/
└── images/
    ├── 2025/
    │   ├── 01/
    │   │   ├── img_20250101_120000_a1b2c3d4.jpg
    │   │   └── img_20250101_130000_e5f6g7h8.png
    │   └── 02/
    │       └── img_20250201_140000_i9j0k1l2.gif
    └── 2024/
        └── 12/
            └── img_20241201_150000_m3n4o5p6.webp
```

## Xử lý Lỗi

### 1. File quá lớn
```json
{
  "success": false,
  "message": "Kích thước file quá lớn. Tối đa: 5MB"
}
```

### 2. Định dạng không hỗ trợ
```json
{
  "success": false,
  "message": "Loại file không được hỗ trợ. Chỉ chấp nhận: image/jpeg,image/png,image/gif,image/webp"
}
```

### 3. File rỗng
```json
{
  "success": false,
  "message": "File ảnh không được để trống"
}
```

## Sử dụng với Postman

### 1. Tạo sản phẩm với ảnh
1. Chọn method `POST`
2. URL: `http://localhost:8084/api/products/with-image`
3. Body: `form-data`
4. Thêm các field:
   - `name`: Coca Cola
   - `description`: Nước ngọt Coca Cola
   - `categoryId`: 1
   - `image`: Chọn file (Type: File)

### 2. Upload ảnh riêng
1. Chọn method `POST`
2. URL: `http://localhost:8084/api/images/upload`
3. Body: `form-data`
4. Thêm field `file`: Chọn file ảnh

### 3. Cập nhật ảnh sản phẩm
1. Chọn method `PUT`
2. URL: `http://localhost:8084/api/products/1/image`
3. Body: `form-data`
4. Thêm field `image`: Chọn file ảnh mới

## Lưu ý Quan trọng

1. **Tự động xóa ảnh cũ**: Khi cập nhật ảnh sản phẩm, hệ thống sẽ tự động xóa ảnh cũ
2. **Tên file duy nhất**: Mỗi file được đặt tên duy nhất với timestamp và UUID
3. **Phân cấp thư mục**: Ảnh được lưu theo năm/tháng để dễ quản lý
4. **Validation**: Hệ thống kiểm tra kích thước, định dạng và nội dung file
5. **Error handling**: Xử lý lỗi chi tiết với thông báo rõ ràng

## Bảo mật

- Chỉ chấp nhận file ảnh hợp lệ
- Giới hạn kích thước file
- Validate content type
- Tạo tên file an toàn (không chứa ký tự đặc biệt)

## Troubleshooting

### Lỗi thường gặp:
1. **File không upload được**: Kiểm tra kích thước và định dạng file
2. **Ảnh không hiển thị**: Kiểm tra đường dẫn và quyền truy cập thư mục
3. **Lỗi permission**: Đảm bảo thư mục upload có quyền ghi
4. **Memory overflow**: Tăng heap size nếu upload file lớn

### Giải pháp:
1. Kiểm tra log để xem lỗi chi tiết
2. Đảm bảo cấu hình đúng trong application.properties
3. Kiểm tra quyền thư mục uploads
4. Restart service sau khi thay đổi cấu hình
