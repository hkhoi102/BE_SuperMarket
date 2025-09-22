# Promotion Service

Dịch vụ quản lý khuyến mãi cho hệ thống Smart Retail.

## 🏗️ Kiến trúc Microservices

Promotion Service hoạt động trong kiến trúc microservices với **API Gateway** làm điểm trung gian:

```
Client → API Gateway (Port 8085) → Promotion Service (Port 8087)
                                → Product Service (Port 8081)
                                → User Service (Port 8082)
                                → Inventory Service (Port 8083)
```

### **Các Service và Port:**
- **API Gateway**: `http://localhost:8085` (Port chính để truy cập tất cả services)
- **Promotion Service**: `http://localhost:8087` (Port nội bộ, chỉ API Gateway truy cập)
- **Product Service**: `http://localhost:8081` (Port nội bộ)
- **User Service**: `http://localhost:8082` (Port nội bộ)
- **Inventory Service**: `http://localhost:8083` (Port nội bộ)

### **🔑 Điểm quan trọng:**
- **Client KHÔNG gọi trực tiếp** các service
- **Client CHỈ gọi API Gateway** trên port 8085
- **API Gateway tự động route** đến service tương ứng
- **Promotion Service endpoints** sẽ là: `http://localhost:8085/api/promotions/...`

## 🗄️ Cấu trúc Database

### 1. PromotionHeader (Chương trình khuyến mãi)
- **id**: Định danh chương trình
- **name**: Tên chương trình (ví dụ: "Giảm giá Tết 2025")
- **type**: Loại khuyến mãi
  - `DISCOUNT_PERCENT` → Giảm theo %
  - `DISCOUNT_AMOUNT` → Giảm theo số tiền
  - `BUY_X_GET_Y` → Mua X tặng Y
- **startDate/endDate**: Thời gian áp dụng
- **createdAt**: Ngày tạo
- **active**: Trạng thái hoạt động
  - **false**: Khuyến mãi bị tắt (không có hiệu lực)
  - **true**: Khuyến mãi đang hoạt động (có hiệu lực nếu trong thời gian)

### 2. PromotionLine (Đối tượng áp dụng)
- **promotionHeaderId**: FK tới PromotionHeader
- **targetType**: Loại đối tượng áp dụng
  - `PRODUCT` → Áp dụng cho một sản phẩm
  - `CATEGORY` → Áp dụng cho cả danh mục
  - `CUSTOMER` → Áp dụng cho nhóm khách hàng
- **targetId**: ID của sản phẩm, danh mục, hoặc khách hàng
- **startDate/endDate**: Thời gian áp dụng cụ thể cho promotion line này
  - **Nếu không set**: Sử dụng thời gian của PromotionHeader
  - **Nếu có set**: Phải nằm trong khoảng thời gian của PromotionHeader
  - **Logic**: `PromotionHeader.startDate ≤ PromotionLine.startDate ≤ PromotionLine.endDate ≤ PromotionHeader.endDate`
- **active**: Trạng thái hoạt động
  - **false**: Promotion line bị tắt
  - **true**: Promotion line đang hoạt động (chỉ khi PromotionHeader cũng active)

### 3. PromotionDetail (Chi tiết điều kiện và mức giảm)
- **promotionLineId**: FK tới PromotionLine
- **discountPercent**: % giảm giá (ví dụ 20%)
- **discountAmount**: Số tiền giảm cố định (ví dụ 50,000đ)
- **conditionQuantity**: Mua tối thiểu bao nhiêu sp
- **minAmount**: Tổng tiền tối thiểu của đơn hàng
- **maxDiscount**: Mức giảm tối đa
- **active**: Trạng thái hoạt động
  - **false**: Promotion detail bị tắt
  - **true**: Promotion detail đang hoạt động (chỉ khi PromotionLine và PromotionHeader cũng active)

## 🔗 Tích hợp với các Service khác

Promotion Service **không gọi trực tiếp** các service khác, mà thông qua **API Gateway**:

### **1. Gọi Product Service:**
```java
// Thay vì: http://localhost:8081/api/products/{id}
// Sử dụng: http://localhost:8085/api/products/{id}
String url = apiGatewayUrl + productServicePath + "/" + productId;
```

### **2. Gọi User Service:**
```java
// Thay vì: http://localhost:8082/api/users/{id}
// Sử dụng: http://localhost:8085/api/users/{id}
String url = apiGatewayUrl + userServicePath + "/" + userId;
```

### **3. Gọi Inventory Service:**
```java
// Thay vì: http://localhost:8083/api/inventory/stock/{id}
// Sử dụng: http://localhost:8085/api/inventory/stock/{id}
String url = apiGatewayUrl + inventoryServicePath + "/stock/" + productId;
```

## 🚀 API Endpoints

**⚠️ Lưu ý:** Tất cả endpoints đều được truy cập qua API Gateway trên port 8085!

### PromotionHeader Management
```
POST   http://localhost:8085/api/promotions/headers                    # Tạo chương trình khuyến mãi
PUT    http://localhost:8085/api/promotions/headers/{id}               # Cập nhật chương trình khuyến mãi
PUT    http://localhost:8085/api/promotions/headers/{id}/activate      # Kích hoạt khuyến mãi
PUT    http://localhost:8085/api/promotions/headers/{id}/deactivate    # Tắt khuyến mãi
DELETE http://localhost:8085/api/promotions/headers/{id}               # Xóa chương trình khuyến mãi
GET    http://localhost:8085/api/promotions/headers/{id}               # Lấy chương trình khuyến mãi theo ID
GET    http://localhost:8085/api/promotions/headers                     # Lấy tất cả chương trình khuyến mãi
GET    http://localhost:8085/api/promotions/headers/active             # Lấy chương trình khuyến mãi đang hoạt động
GET    http://localhost:8085/api/promotions/headers/active/date        # Lấy chương trình khuyến mãi đang hiệu lực theo ngày
GET    http://localhost:8085/api/promotions/headers/search             # Tìm kiếm theo tên
```

### PromotionLine Management
```
POST   http://localhost:8085/api/promotions/lines                      # Tạo promotion line
PUT    http://localhost:8085/api/promotions/lines/{id}/activate        # Kích hoạt promotion line
PUT    http://localhost:8085/api/promotions/lines/{id}/deactivate      # Tắt promotion line
GET    http://localhost:8085/api/promotions/headers/{id}/lines         # Lấy promotion lines của header (chỉ active)
GET    http://localhost:8085/api/promotions/headers/{id}/lines/all     # Lấy tất cả promotion lines của header
```

### PromotionDetail Management
```
POST   http://localhost:8085/api/promotions/details                    # Tạo promotion detail
PUT    http://localhost:8085/api/promotions/details/{id}/activate      # Kích hoạt promotion detail
PUT    http://localhost:8085/api/promotions/details/{id}/deactivate    # Tắt promotion detail
GET    http://localhost:8085/api/promotions/lines/{id}/details         # Lấy promotion details của line (chỉ active)
GET    http://localhost:8085/api/promotions/lines/{id}/details/all     # Lấy tất cả promotion details của line
```

### Promotion Calculation
```
POST   http://localhost:8085/api/promotions/calculation/order       # Tính toán khuyến mãi cho đơn hàng
POST   http://localhost:8085/api/promotions/calculation/product     # Tính toán khuyến mãi cho sản phẩm
GET    http://localhost:8085/api/promotions/calculation/check/{id}  # Kiểm tra khuyến mãi có sẵn
```

## 📖 Ví dụ sử dụng

### 1. Tạo chương trình khuyến mãi giảm giá 20% (mặc định inactive)

```bash
curl -X POST http://localhost:8085/api/promotions/headers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Khuyến mãi hè – Giảm giá 20%",
    "type": "DISCOUNT_PERCENT",
    "startDate": "2025-06-01",
    "endDate": "2025-08-31",
    "active": false
  }'
```

**Lưu ý:** Mặc định `active = false` để có thể chuẩn bị trước khi kích hoạt.

### 2. Kích hoạt khuyến mãi

```bash
curl -X PUT http://localhost:8085/api/promotions/headers/1/activate
```

**Response:** `"Khuyến mãi đã được kích hoạt thành công"`

### 3. Tạo promotion line áp dụng cho danh mục

```bash
curl -X POST http://localhost:8085/api/promotions/lines \
  -H "Content-Type: application/json" \
  -d '{
    "promotionHeaderId": 1,
    "targetType": "CATEGORY",
    "targetId": 5,
    "startDate": "2025-06-01",
    "endDate": "2025-08-31",
    "active": true
  }'
```

**Lưu ý về thời gian:**
- **startDate/endDate**: Có thể để trống (sẽ sử dụng thời gian của PromotionHeader)
- **Nếu set**: Phải nằm trong khoảng thời gian của PromotionHeader
- **Ví dụ**: PromotionHeader (01/06 - 31/08) → PromotionLine có thể (15/06 - 15/08)

### 4. Tạo promotion detail với điều kiện

```bash
curl -X POST http://localhost:8085/api/promotions/details \
  -H "Content-Type: application/json" \
  -d '{
    "promotionLineId": 1,
    "discountPercent": 20.0,
    "minAmount": 200000,
    "maxDiscount": 100000,
    "active": true
  }'
```

### 5. Tắt khuyến mãi tạm thời (không xóa)

```bash
curl -X PUT http://localhost:8085/api/promotions/headers/1/deactivate
```

**Response:** `"Khuyến mãi đã được tắt thành công"`

### 6. Tính toán khuyến mãi cho đơn hàng

```bash
curl -X POST http://localhost:8085/api/promotions/calculation/order \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 123,
    "products": [
      {
        "productId": 1,
        "categoryId": 5,
        "quantity": 3,
        "unitPrice": 50000
      }
    ]
  }'
```

## 🎯 Logic hoạt động của trường Active

### **1. PromotionHeader.active:**
- **false**: Khuyến mãi bị tắt hoàn toàn, không có hiệu lực
- **true**: Khuyến mãi có thể có hiệu lực (nếu trong thời gian)

### **2. PromotionLine.active:**
- **false**: Promotion line bị tắt, không áp dụng
- **true**: Promotion line hoạt động (chỉ khi PromotionHeader.active = true)

### **3. PromotionDetail.active:**
- **false**: Promotion detail bị tắt, không áp dụng
- **true**: Promotion detail hoạt động (chỉ khi cả PromotionLine và PromotionHeader đều active)

### **4. Luồng kiểm tra khi tính toán:**
```
1. PromotionHeader.active = true?
   ↓
2. PromotionHeader trong thời gian hiệu lực?
   ↓
3. PromotionLine.active = true?
   ↓
4. PromotionDetail.active = true?
   ↓
5. Áp dụng khuyến mãi
```

## 🎯 Các loại khuyến mãi được hỗ trợ

### 1. Giảm giá theo phần trăm (DISCOUNT_PERCENT)
- Áp dụng giảm giá theo % cho sản phẩm/danh mục
- Có thể thiết lập điều kiện số lượng và tổng tiền tối thiểu
- Có thể giới hạn mức giảm tối đa

### 2. Giảm giá theo số tiền cố định (DISCOUNT_AMOUNT)
- Áp dụng giảm giá cố định (ví dụ: giảm 50,000đ)
- Thường áp dụng cho khuyến mãi cấp đơn hàng
- Có thể thiết lập điều kiện tổng tiền tối thiểu

### 3. Mua X tặng Y (BUY_X_GET_Y)
- Khi mua X sản phẩm thì được tặng Y sản phẩm
- Ví dụ: Mua 2 tặng 1, Mua 3 tặng 1
- Tự động tính toán số lượng được tặng

## 🔧 Cài đặt và chạy

### 1. Cài đặt dependencies
```bash
mvn clean install
```

### 2. Cấu hình database
Chỉnh sửa `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/promotion_db
spring.datasource.username=root
spring.datasource.password=sapassword
```

### 3. Cấu hình API Gateway
```properties
app.api-gateway.url=http://localhost:8085
app.product-service.path=/api/products
app.user-service.path=/api/users
app.inventory-service.path=/api/inventory
```

### 4. Chạy service
```bash
mvn spring-boot:run
```

Service sẽ chạy trên port 8087 (port nội bộ).

### 5. Truy cập qua API Gateway
Tất cả API calls sẽ thông qua: `http://localhost:8085/api/promotions/...`

### 6. Cấu hình API Gateway (Quan trọng!)
Để API Gateway có thể route `/api/promotions/*` đến Promotion Service, bạn cần:

#### **A. Thêm route trong API Gateway:**
```properties
# Trong api-gateway/src/main/resources/application.properties
spring.cloud.gateway.routes[8].id=promotion-service
spring.cloud.gateway.routes[8].uri=lb://promotion-service
spring.cloud.gateway.routes[8].predicates[0]=Path=/api/promotions/**
```

#### **B. Đảm bảo Eureka Server đang chạy:**
```bash
# Eureka Server phải chạy trên port 8761
# http://localhost:8761
```

#### **C. Promotion Service sẽ tự động đăng ký với Eureka:**
- Service name: `promotion-service`
- Port: 8087
- Health check: `/actuator/health`

## 🧪 Testing

### 1. Health Check (qua API Gateway)
```bash
curl http://localhost:8085/api/promotions/health
```

### 2. Tạo chương trình khuyến mãi (qua API Gateway)
```bash
curl -X POST http://localhost:8085/api/promotions/headers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Promotion",
    "type": "DISCOUNT_PERCENT",
    "startDate": "2025-01-01",
    "endDate": "2025-12-31"
  }'
```

## 📝 Ghi chú quan trọng

- **API Gateway**: Tất cả requests đều đi qua API Gateway (port 8085)
- **Service Discovery**: API Gateway tự động route requests đến service tương ứng
- **Load Balancing**: API Gateway có thể phân phối tải giữa các instance của service
- **Security**: Authentication/Authorization được xử lý ở API Gateway
- **Monitoring**: API Gateway cung cấp metrics và logging tập trung
- **Single Port**: Client chỉ cần nhớ một port duy nhất (8085) để truy cập tất cả services

## 🔄 Luồng hoạt động

1. **Client** gửi request đến **API Gateway** (port 8085)
2. **API Gateway** xác thực và route request đến **Promotion Service** (port 8087)
3. **Promotion Service** xử lý business logic
4. Nếu cần dữ liệu từ service khác, **Promotion Service** gọi **API Gateway** (port 8085)
5. **API Gateway** route request đến service tương ứng
6. **Promotion Service** nhận response và xử lý tiếp
7. **Promotion Service** trả kết quả về **API Gateway**
8. **API Gateway** trả kết quả về **Client**

## 🌐 Kiến trúc Network

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Client App    │───▶│  API Gateway    │───▶│ Promotion       │
│                 │    │  Port: 8085     │    │ Service         │
│                 │    │                 │    │ Port: 8087      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                                ├───▶ Product Service (Port 8081)
                                ├───▶ User Service (Port 8082)
                                └───▶ Inventory Service (Port 8083)
```

**Kết quả:** Client chỉ cần gọi `http://localhost:8085` để truy cập tất cả services!
