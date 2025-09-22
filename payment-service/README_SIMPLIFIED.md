# Payment Service - Simplified Integration

## Tổng quan
Payment Service đã được đơn giản hóa để tránh lỗi khi gọi Order Service. Thay vào đó, Frontend sẽ chịu trách nhiệm kiểm tra và cập nhật trạng thái thanh toán.

## Cách hoạt động

### 1. Tạo ý định thanh toán
- Frontend gọi Order Service để tạo đơn hàng với `paymentMethod: "BANK_TRANSFER"`
- Order Service tự động gọi Payment Service để tạo ý định thanh toán
- Trả về thông tin QR code và chuyển khoản cho Frontend

### 2. Xử lý webhook
- Payment Service nhận webhook từ SePay
- Chỉ log thông tin, không gọi Order Service
- Trả về `{"status": "ok", "message": "received"}`

### 3. Kiểm tra trạng thái thanh toán
- Frontend sử dụng polling để kiểm tra trạng thái
- Gọi trực tiếp Order Service: `GET /api/orders/{id}/payment-status`
- Cập nhật trạng thái khi cần: `PUT /api/orders/{id}/payment-status`

## API Endpoints

### Payment Service
- `POST /api/payments/sepay/intent` - Tạo ý định thanh toán
- `POST /api/payments/sepay/webhook` - Nhận webhook từ SePay
- `GET /api/payments/health` - Health check
- `GET /api/payments/status/{orderId}` - Kiểm tra trạng thái (hướng dẫn)

### Order Service
- `GET /api/orders/{id}/payment-status` - Kiểm tra trạng thái thanh toán
- `PUT /api/orders/{id}/payment-status` - Cập nhật trạng thái thanh toán

## Cách test

### 1. Khởi động services
```bash
# Terminal 1: Eureka Server
cd discovery-server && mvn spring-boot:run

# Terminal 2: API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 3: Order Service
cd order-service && mvn spring-boot:run

# Terminal 4: Payment Service
cd payment-service && mvn spring-boot:run
```

### 2. Test Payment Service
```bash
cd payment-service
chmod +x test-simple.sh
./test-simple.sh
```

### 3. Test với Postman
```bash
# Test webhook
curl -X POST http://localhost:8090/api/payments/sepay/webhook \
  -H "Content-Type: application/json" \
  -d @test-webhook-simple.json
```

## Lợi ích

1. **Tránh lỗi**: Không còn lỗi "Invalid HTTP method" hoặc "ApplicationContext"
2. **Đơn giản**: Payment Service chỉ xử lý thanh toán, không gọi service khác
3. **Linh hoạt**: Frontend có thể xử lý logic phức tạp
4. **Tin cậy**: Ít điểm lỗi hơn trong luồng xử lý

## Lưu ý

- Webhook vẫn được nhận và log thông tin
- Frontend cần implement polling để kiểm tra trạng thái
- Có thể sử dụng WebSocket để cập nhật real-time
- Nên có timeout để tránh polling vô hạn
