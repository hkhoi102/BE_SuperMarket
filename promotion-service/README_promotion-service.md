## Promotion Service API Guide (via API Gateway)

Base URL: `http://localhost:8085/api/promotions`

### Health
- GET `/health`
  - 200 OK: "Promotion Service is running!"

### Promotion Header
- POST `/headers`
  - Body:
    ```json
    {
      "name": "Khuyến mãi hè – Giảm giá 20%",
      "type": "DISCOUNT_PERCENT",
      "startDate": "2025-06-01",
      "endDate": "2025-08-31",
      "active": true
    }
    ```
- PUT `/headers/{id}`
  - Body giống POST, các field cần cập nhật
- PUT `/headers/{id}/activate`
- PUT `/headers/{id}/deactivate`
- DELETE `/headers/{id}`
- GET `/headers/{id}`
- GET `/headers`
- GET `/headers/active`
- GET `/headers/active/date?date=2025-06-15`
- GET `/headers/search?name=he`

### Promotion Line
- POST `/lines`
  - Body:
    ```json
    {
      "promotionHeaderId": 1,
      "targetType": "PRODUCT",     // PRODUCT | CATEGORY | CUSTOMER
      "targetId": 100,
      "startDate": "2025-06-01",   // optional
      "endDate": "2025-08-31",     // optional
      "active": true
    }
    ```
- PUT `/lines/{id}/activate`
- PUT `/lines/{id}/deactivate`
- GET `/headers/{headerId}/lines/active`
- GET `/headers/{headerId}/lines/all`

### Promotion Detail
- POST `/details`
  - Tạo rule theo 3 loại:
    - DISCOUNT_PERCENT: set `discountPercent`, optional `minAmount`, `maxDiscount`
    - DISCOUNT_AMOUNT: set `discountAmount`, optional `minAmount`, `maxDiscount`
    - BUY_X_GET_Y: set `conditionQuantity` (X) và `freeQuantity` (Y), optional `maxDiscount`
  - Body ví dụ:
    ```json
    {
      "promotionLineId": 10,
      "discountPercent": 20.0,
      "minAmount": 200000,
      "maxDiscount": 100000,
      "active": true
    }
    ```
    ```json
    {
      "promotionLineId": 11,
      "discountAmount": 50000,
      "minAmount": 500000,
      "active": true
    }
    ```
    ```json
    {
      "promotionLineId": 12,
      "conditionQuantity": 3,
      "freeQuantity": 2,
      "maxDiscount": 100000,
      "active": true
    }
    ```
- PUT `/details/{id}/activate`
- PUT `/details/{id}/deactivate`
- GET `/lines/{lineId}/details/active`
- GET `/lines/{lineId}/details/all`

Notes
- Header/Line/Detail phải `active` và trong thời gian hiệu lực mới áp dụng.
- `PromotionLine.startDate/endDate` có thể bỏ trống để thừa hưởng từ Header.

### Calculation APIs

#### 1) Tính khuyến mãi cho đơn hàng (product-level + bill-level)
- POST `/calculation/order`
  - Body:
    ```json
    {
      "customerId": 123,
      "products": [
        { "productId": 1, "categoryId": 5, "quantity": 3, "unitPrice": 50000 },
        { "productId": 2, "categoryId": 6, "quantity": 1, "unitPrice": 120000 }
      ]
    }
    ```
  - Logic:
    - Product-level: được cộng dồn nhiều rule (percent/amount/BUY_X_GET_Y) nếu cùng thỏa.
    - Bill-level: chỉ chọn 1 rule tốt nhất (percent/amount), không cộng dồn các bill rule.
    - BUY_X_GET_Y: nếu `quantity >= X` thì giảm `Y × unitPrice` (1 lần), giới hạn bởi `maxDiscount`.

#### 2) Tính khuyến mãi cho một sản phẩm
- POST `/calculation/product`
  - Body:
    ```json
    { "productId": 1, "categoryId": 5, "quantity": 5, "unitPrice": 20000 }
    ```
  - Trả về chi tiết subtotal, discountAmount, finalPrice, appliedPromotions.

#### 3) Tính giảm theo bill (không cần chi tiết sản phẩm)
- POST `/calculation/bill`
  - Body:
    ```json
    { "totalAmount": 1000000 }
    ```
  - Logic: xét các rule bill-level (percent/amount), chọn mức giảm cao nhất, áp dụng `maxDiscount` nếu có.

### BUY_X_GET_Y – cách tạo nhanh
1) POST `/headers` với `type = BUY_X_GET_Y`, `active = true`
2) POST `/lines` (PRODUCT hoặc CATEGORY), `active = true`
3) POST `/details` với `conditionQuantity` (X) và `freeQuantity` (Y)
4) Gọi `/calculation/order` với sản phẩm tương ứng

### Ghi chú triển khai
- Tất cả request đi qua API Gateway (`lb://` tới promotion-service qua Eureka).
- Nếu DB chưa có cột `free_quantity` cho BUY_X_GET_Y, thêm:
  ```sql
  ALTER TABLE promotion_details ADD COLUMN free_quantity INT NULL AFTER condition_quantity;
  ```

### Lỗi thường gặp
- 200 OK nhưng discount = 0:
  - Kiểm tra ngày hiện tại có trong khoảng `startDate/endDate` của Header/Line.
  - Kiểm tra `active = true` cho cả Header/Line/Detail.
  - Kiểm tra `minAmount`, `conditionQuantity` có thỏa không.

### Postman Collection
- File mẫu: `Promotion-Service-Postman-Collection.json` trong thư mục `promotion-service/`
- Import và thay `baseUrl` nếu cần.


