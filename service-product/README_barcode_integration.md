# Barcode Integration trong Product Service

## Tổng quan
Product Service hiện tại hỗ trợ tạo sản phẩm kèm theo barcode/QR code trong một lần gọi API duy nhất.

## API Endpoints

### 1. Tạo sản phẩm với barcode
**POST** `/api/products`

**Request Body:**
```json
{
  "name": "Coca Cola",
  "description": "Nước ngọt Coca Cola 330ml",
  "imageUrl": "https://example.com/coca-cola.jpg",
  "expirationDate": "2025-12-31",
  "categoryId": 1,
  "initialPrice": 15000,
  "defaultUnitId": 1,
  "barcodes": [
    {
      "code": "8934567890123",
      "type": "EAN13"
    },
    {
      "code": "https://qr.example.com/coca-cola-123",
      "type": "QR"
    }
  ]
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Coca Cola",
  "description": "Nước ngọt Coca Cola 330ml",
  "imageUrl": "https://example.com/coca-cola.jpg",
  "expirationDate": "2025-12-31",
  "categoryId": 1,
  "categoryName": "Nước giải khát",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "active": true,
  "initialPrice": 15000,
  "defaultUnitId": 1,
  "productUnits": [
    {
      "id": 1,
      "unitName": "Lon",
      "conversionRate": 1,
      "isDefault": true,
      "currentPrice": 15000,
      "currentStock": 0
    }
  ]
}
```

### 2. Tìm sản phẩm theo barcode/QR code
**GET** `/api/products/by-code/{code}`

**Ví dụ:** `GET /api/products/by-code/8934567890123`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt Coca Cola 330ml",
    "imageUrl": "https://example.com/coca-cola.jpg",
    "expirationDate": "2025-12-31",
    "categoryId": 1,
    "categoryName": "Nước giải khát",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00",
    "active": true,
    "productUnits": [
      {
        "id": 1,
        "unitName": "Lon",
        "conversionRate": 1,
        "isDefault": true,
        "currentPrice": 15000,
        "currentStock": 100
      }
    ]
  }
}
```

### 3. Thêm barcode cho ProductUnit
**POST** `/api/products/units/{productUnitId}/barcodes`

**Request Body:**
```json
{
  "code": "8934567890124",
  "type": "EAN13"
}
```

### 4. Xóa barcode mapping
**DELETE** `/api/products/barcodes/{id}`

## Các loại barcode được hỗ trợ

- **EAN13**: Mã vạch chuẩn 13 số (ví dụ: 8934567890123)
- **UPC**: Mã vạch 12 số (ví dụ: 123456789012)
- **QR**: Mã QR code (ví dụ: https://qr.example.com/product-123)

## Luồng hoạt động

1. **Tạo sản phẩm**: Gọi API `POST /api/products` với trường `barcodes` (optional)
2. **Hệ thống tự động**:
   - Tạo sản phẩm
   - Tạo ProductUnit mặc định
   - Tạo PriceList với giá ban đầu
   - Tạo BarcodeMapping cho mỗi barcode được cung cấp
3. **Quét barcode**: Sử dụng API `GET /api/products/by-code/{code}` để lấy thông tin sản phẩm

## Lưu ý

- Barcode sẽ được gán cho ProductUnit mặc định (đơn vị cơ bản)
- Mỗi barcode phải là duy nhất trong hệ thống
- Nếu không cung cấp `barcodes`, sản phẩm vẫn được tạo bình thường
- Có thể thêm/xóa barcode sau này bằng các API riêng biệt

## Test với Postman

1. **Tạo sản phẩm với barcode:**
   - Method: POST
   - URL: `http://localhost:8085/api/products`
   - Body: JSON với trường `barcodes`

2. **Quét barcode:**
   - Method: GET
   - URL: `http://localhost:8085/api/products/by-code/{code}`

3. **Thêm barcode mới:**
   - Method: POST
   - URL: `http://localhost:8085/api/products/units/{productUnitId}/barcodes`
   - Body: JSON với `code` và `type`

4. **Xóa barcode:**
   - Method: DELETE
   - URL: `http://localhost:8085/api/products/barcodes/{id}`
