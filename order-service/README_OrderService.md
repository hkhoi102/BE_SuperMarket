# Order Service - Smart Retail Backend

## Tổng quan
Order Service quản lý đơn hàng và yêu cầu trả hàng trong hệ thống Smart Retail. Service này cung cấp đầy đủ các API để tạo, cập nhật, hủy đơn hàng và xử lý yêu cầu trả hàng.

## Cấu hình
- **Port:** 8088 (Direct) hoặc 8085 (via API Gateway)
- **Database:** order_db
- **Service Discovery:** Eureka Client
- **Security:** JWT Authentication
- **Integration:** Feign Clients với các service khác qua API Gateway

## API Endpoints

### 🛒 **ORDER MANAGEMENT**

#### Tạo đơn hàng mới
```http
POST /api/orders
Content-Type: application/json
Authorization: Bearer YOUR_JWT_TOKEN

{
  "orderDetails": [
    {
      "productUnitId": 1,
      "quantity": 2
    }
  ],
  "promotionAppliedId": 1,
  "paymentMethod": "COD" // hoặc "BANK_TRANSFER"
}
```

#### Lấy danh sách đơn hàng
```http
GET /api/orders?page=0&size=10&customerId=1&status=PENDING
```

#### Xem chi tiết đơn hàng
```http
GET /api/orders/{id}
```

#### Cập nhật trạng thái đơn hàng
```http
PATCH /api/orders/{id}/status
Content-Type: application/json

{
  "status": "CONFIRMED",
  "note": "Đã xác nhận đơn hàng"
}
```

#### Hủy đơn hàng
```http
DELETE /api/orders/{id}
```

### 📦 **ORDER DETAILS MANAGEMENT**

#### Lấy danh sách sản phẩm trong đơn hàng
```http
GET /api/orders/{id}/details
```

#### Thêm sản phẩm vào đơn hàng
```http
POST /api/orders/{id}/details
Content-Type: application/json

{
  "productUnitId": 2,
  "quantity": 1
}
```

#### Cập nhật số lượng sản phẩm
```http
PATCH /api/orders/{id}/details/{detailId}
Content-Type: application/json

{
  "quantity": 3
}
```

#### Xóa sản phẩm khỏi đơn hàng
```http
DELETE /api/orders/{id}/details/{detailId}
```

### 🔄 **RETURN ORDER MANAGEMENT**

#### Tạo yêu cầu trả hàng
```http
POST /api/returns
Content-Type: application/json
Authorization: Bearer YOUR_JWT_TOKEN

{
  "orderId": 1,
  "reason": "Sản phẩm bị lỗi",
  "returnDetails": [
    {
      "orderDetailId": 1,
      "quantity": 1
    }
  ]
}
```

#### Lấy danh sách yêu cầu trả hàng
```http
GET /api/returns?page=0&size=10&customerId=1&status=REQUESTED
```

#### Xem chi tiết yêu cầu trả hàng
```http
GET /api/returns/{id}
```

#### Duyệt yêu cầu trả hàng
```http
PUT /api/returns/{id}/approve
```

#### Từ chối yêu cầu trả hàng
```http
PUT /api/returns/{id}/reject
```

#### Hoàn thành trả hàng
```http
PUT /api/returns/{id}/complete
```

#### Cập nhật trạng thái yêu cầu trả hàng
```http
PATCH /api/returns/{id}/status
Content-Type: application/json

{
  "status": "APPROVED",
  "adminNote": "Đã duyệt yêu cầu trả hàng"
}
```

## Trạng thái đơn hàng (Order Status)
- `PENDING` - Chờ xử lý
- `CONFIRMED` - Đã xác nhận
- `DELIVERING` - Đang giao hàng
- `COMPLETED` - Hoàn thành
- `CANCELLED` - Đã hủy

### Phương thức & trạng thái thanh toán
- `paymentMethod`: `COD` | `BANK_TRANSFER`
- `paymentStatus`: `UNPAID` | `PAID`

## Trạng thái yêu cầu trả hàng (Return Status)
- `REQUESTED` - Khách yêu cầu trả hàng
- `APPROVED` - Đã duyệt
- `REJECTED` - Từ chối
- `COMPLETED` - Hoàn thành trả hàng

## Tính năng chính

### ✅ **Order Management**
- Tạo đơn hàng với tính tổng tiền tự động
- Quản lý trạng thái đơn hàng
- Hủy đơn hàng (chỉ khi PENDING hoặc CONFIRMED)
- Phân trang và tìm kiếm đơn hàng

### ✅ **Order Details Management**
- Thêm/xóa/sửa sản phẩm trong đơn hàng
- Cập nhật số lượng sản phẩm
- Tính subtotal tự động

### ✅ **Return Order Management**
- Tạo yêu cầu trả hàng
- Duyệt/từ chối yêu cầu trả hàng
- Hoàn thành quá trình trả hàng
- Tính tiền hoàn trả tự động

### ✅ **Business Rules**
- Chỉ cho phép hủy đơn hàng khi PENDING hoặc CONFIRMED
- Chỉ cho phép trả hàng khi đơn hàng đã COMPLETED
- Kiểm tra số lượng trả hàng không vượt quá số lượng đã mua
- Tự động tính tổng tiền và subtotal

## Tích hợp với các Service khác

### 🔗 **Product Service** (Port: 8084)
- Lấy thông tin sản phẩm và giá cả từ ProductUnit
- Kiểm tra giá hiện tại của sản phẩm
- **API:** `GET /api/product-units/{id}`, `GET /api/price-lists/product-unit/{productUnitId}/current`

### 🔗 **Customer Service** (Port: 8083)
- Lấy thông tin khách hàng từ JWT token
- Xác thực customer ID từ user ID trong token
- **API:** `GET /api/customers/by-user/{userId}`, `GET /api/customers/me`

### 🔗 **Promotion Service** (Port: 8087)
- Áp dụng khuyến mãi cho đơn hàng
- Tính toán giảm giá tự động
- **API:** `POST /api/promotions/calculate`, `GET /api/promotions/headers/{id}`

### 🔗 **Inventory Service** (Port: 8086)
- Kiểm tra tồn kho trước khi tạo đơn hàng
- Xuất kho khi đơn hàng chuyển sang DELIVERING
- Nhập kho khi hoàn thành trả hàng
- **API:** `GET /api/inventory/stock/product-unit/{productUnitId}`, `POST /api/inventory/outbound`, `POST /api/inventory/inbound/process`, `POST /api/inventory/inbound/bulk`

## JWT Authentication

Order Service sử dụng JWT token để xác thực và lấy thông tin customer. Tất cả các API (trừ health check) đều yêu cầu JWT token trong header Authorization.

### Cách sử dụng JWT Token:
```http
Authorization: Bearer YOUR_JWT_TOKEN_HERE
```

### Lấy JWT Token:
1. Đăng nhập qua User Service hoặc Customer Service
2. Lấy JWT token từ response
3. Sử dụng token trong header Authorization cho tất cả request

### Thông tin trong JWT Token:
- `sub`: Username/Email
- `userId`: User ID để lấy thông tin customer
- `exp`: Expiration time

## Health Check
```http
GET /api/health
```

## Cấu hình bổ sung
- `app.order.max-items-per-order=100` - Số lượng sản phẩm tối đa trong 1 đơn hàng
- `app.order.auto-cancel-hours=24` - Tự động hủy đơn hàng sau 24h nếu chưa xử lý
- `app.return.max-days-after-completion=30` - Thời gian tối đa để yêu cầu trả hàng sau khi hoàn thành

## Database Schema

### Orders Table
- id, customer_id, total_amount, status, promotion_applied_id, created_at, updated_at

### Order_Details Table
- id, order_id, product_unit_id, quantity, unit_price, subtotal

### Return_Orders Table
- id, order_id, customer_id, status, reason, created_at, processed_at

### Return_Details Table
- id, return_order_id, order_detail_id, quantity, refund_amount

---

## Postman Testing Guide

### Environment
- baseUrl: `http://localhost:8088` (Trực tiếp) hoặc qua API Gateway `http://localhost:8085`
- Authorization: `Bearer <JWT_TOKEN>` (từ Auth/User Service)

### 1) Tạo đơn hàng và chi tiết
- Tạo đơn hàng:
```http
POST {{baseUrl}}/api/orders
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "orderDetails": [
    { "productUnitId": 1, "quantity": 2 },
    { "productUnitId": 4, "quantity": 4 }
  ]
}
```

- Lấy chi tiết đơn:
```http
GET {{baseUrl}}/api/orders/{{orderId}}
Authorization: Bearer {{token}}
```

### 2) Cập nhật giỏ hàng (tuỳ chọn)
- Thêm sản phẩm:
```http
POST {{baseUrl}}/api/orders/{{orderId}}/details
Authorization: Bearer {{token}}
Content-Type: application/json

{ "productUnitId": 2, "quantity": 1 }
```

- Sửa số lượng:
```http
PATCH {{baseUrl}}/api/orders/{{orderId}}/details/{{detailId}}
Authorization: Bearer {{token}}
Content-Type: application/json

{ "quantity": 3 }
```

- Xoá dòng:
```http
DELETE {{baseUrl}}/api/orders/{{orderId}}/details/{{detailId}}
Authorization: Bearer {{token}}
```

### 3) Chuyển trạng thái đơn và hoàn tất
- Cập nhật trạng thái (ví dụ CONFIRMED → DELIVERING → COMPLETED):
```http
PATCH {{baseUrl}}/api/orders/{{orderId}}/status
Authorization: Bearer {{token}}
Content-Type: application/json

{ "status": "COMPLETED" }
```

### 4) Tạo và xử lý trả hàng (Return)
- Tạo yêu cầu trả hàng:
```http
POST {{baseUrl}}/api/returns
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "orderId": {{orderId}},
  "reason": "Trả một phần sản phẩm",
  "returnDetails": [
    { "orderDetailId": {{detailId1}}, "quantity": 1 },
    { "orderDetailId": {{detailId2}}, "quantity": 2 }
  ]
}
```

- Duyệt yêu cầu:
```http
PUT {{baseUrl}}/api/returns/{{returnId}}/approve
Authorization: Bearer {{token}}
```

- Hoàn thành trả hàng (sẽ nhập kho và tính lại khuyến mãi):
```http
PUT {{baseUrl}}/api/returns/{{returnId}}/complete
Authorization: Bearer {{token}}
```

Kỳ vọng sau khi complete:
- Các dòng `order_details` giảm số lượng; nếu giữ lịch sử, dòng có thể về `quantity=0`, `subtotal=0` mà không bị xoá.
- `discountAmount`, `totalAmount` của đơn được tính lại theo khuyến mãi hiện hành.

### 5) Kiểm tra lại đơn hàng
```http
GET {{baseUrl}}/api/orders/{{orderId}}
Authorization: Bearer {{token}}
```
Xác nhận trường:
- `orderDetails` phản ánh số lượng còn lại sau trả hàng
- `totalAmount` và `discountAmount` đã cập nhật

### 6) Health check
```http
GET {{baseUrl}}/api/returns/health
```
