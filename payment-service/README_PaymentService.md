# Payment Service - SePay Bank Transfer (Real-friendly)

## Mục tiêu
- Cung cấp API tạo ý định thanh toán chuyển khoản (SePay) và tiện ích đối chiếu giao dịch.
- Hỗ trợ test nhanh bằng Postman theo luồng thực tế: tạo QR → chuyển khoản thật → BE đối chiếu giao dịch → cập nhật đơn hàng.

## Cấu hình
- Port: `8090`
- Sửa trong `src/main/resources/application.properties`:
```
sepay.api-url=https://api.sepay.vn
sepay.userapi-url=https://my.sepay.vn/userapi
sepay.api-key=<API_KEY_SEPAY>          # bắt buộc để gọi userapi
sepay.webhook-verify=false

# Tài khoản nhận chuyển khoản
sepay.account-number=14439581
sepay.account-name=SMART RETAIL
sepay.bank-code=ACB
sepay.qr-base-url=https://qr.sepay.vn/img
```

## API

### 1) Tạo ý định thanh toán (QR chuyển khoản)
```http
POST /api/payments/sepay/intent
Content-Type: application/json

{
  "orderId": 123,
  "amount": 200000,
  "description": "Thanh toan don hang #123",
  "bankCode": "ACB"    // khuyến nghị trùng ngân hàng tài khoản nhận
}
```
- Response (ví dụ):
```json
{
  "qrContent": "https://qr.sepay.vn/img?bank=ACB&acc=14439581&template=compact&amount=200000&des=ORDER123-ABC123",
  "accountNumber": "14439581",
  "accountName": "SMART RETAIL",
  "bankCode": "ACB",
  "transferContent": "ORDER123-ABC123",
  "referenceId": "SEPAY-REF-..."
}
```

### 2) Lấy danh sách giao dịch gần nhất (proxy SePay)
```http
GET /api/payments/sepay/transactions?limit=20
```
- Không cần header (service tự dùng `sepay.api-key`).
- Tham số `accountNumber` (optional) nếu cần xem số khác.

### 3) Kiểm tra giao dịch khớp tuyệt đối theo token ORDER+mã
```http
GET /api/payments/sepay/match?content=ORDER167e2b24&amount=2000&limit=20
```
- `content`: bắt buộc, phải đúng định dạng `ORDER` + mã chữ/số. Ví dụ: `ORDER167e2b24`.
- `amount`: optional; nếu truyền sẽ so sánh chính xác số tiền (VND).
- Trả về `success=true` kèm `transaction` nếu tìm thấy token đứng độc lập trong `transaction_content`.

### 4) Webhook (tùy chọn, hiện chỉ log)
```http
POST /api/payments/sepay/webhook
Content-Type: application/json
```
- Hiện tại chỉ ghi log và trả `{"status":"ok"}` để tránh lỗi; không tự cập nhật đơn hàng.

### 5) Health
```http
GET /api/payments/health
```

## Postman Testing Guide (End-to-End)
1. Khởi động service: `mvn spring-boot:run` (payment-service) và API Gateway.
2. Tạo đơn hàng (Order Service) với `paymentMethod = BANK_TRANSFER` ⇒ nhận `paymentInfo.transferContent`.
3. Hoặc gọi trực tiếp tạo intent:
   - POST `/api/payments/sepay/intent` như trên ⇒ nhận `qrContent`, `transferContent`.
4. Dùng app ngân hàng quét `qrContent` và chuyển khoản thật:
   - STK/ngân hàng: theo response,
   - Số tiền: đúng `amount`,
   - Nội dung: đúng `transferContent` (copy y nguyên).
5. Đối chiếu giao dịch:
   - GET `/api/payments/sepay/match?content=ORDERxxxx&amount=yyy` ⇒ `success=true` nếu khớp.
6. Cập nhật đơn hàng (thủ công hoặc do FE gọi):
```http
PUT /api/orders/{orderId}/payment-status
Content-Type: application/json

{ "paymentStatus": "PAID" }
```
7. Kiểm tra lại:
```http
GET /api/orders/{orderId}/payment-status
```

## Postman Snippets
- Tạo intent nhanh (Gateway):
```
POST http://localhost:8085/api/payments/sepay/intent
Content-Type: application/json

{
  "orderId": 11,
  "amount": 2000,
  "description": "Thanh toan don #11",
  "bankCode": "ACB"
}
```
- Đối chiếu khớp tuyệt đối:
```
GET http://localhost:8085/api/payments/sepay/match?content=ORDER167e2b24&amount=2000&limit=20
```
- Cập nhật đơn hàng đã thanh toán:
```
PUT http://localhost:8085/api/orders/11/payment-status
Content-Type: application/json

{ "paymentStatus": "PAID" }
```

## Ghi chú
- Token chỉ hợp lệ khi đúng định dạng `ORDER` + mã chữ/số và xuất hiện độc lập trong `transaction_content`.
- Nếu muốn tự động hoá (polling 10s/lần), có thể bổ sung endpoint “watch” dựa trên `match` ở trên.

