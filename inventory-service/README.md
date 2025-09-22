# Inventory Service

Dịch vụ quản lý kho hàng cho hệ thống Smart Retail, cung cấp các API để quản lý kho, vị trí lưu trữ, nhập/xuất kho, chuyển kho và kiểm kê.

## Tính năng chính

### 1. Quản lý kho (Warehouse)
- ✅ Tạo kho mới
- ✅ Danh sách kho
- ✅ Chi tiết kho
- ✅ Cập nhật kho
- ✅ Xóa kho (soft delete)

### 2. Quản lý vị trí trong kho (Stock Location)
- ✅ Tạo vị trí lưu trữ
- ✅ Danh sách vị trí
- ✅ Cập nhật vị trí
- ✅ Xóa vị trí (soft delete)

### 3. Nhập kho (Inbound)
- ✅ Import file Excel/CSV để nhập kho
- ✅ Danh sách phiếu nhập kho
- ✅ Chi tiết phiếu nhập

### 4. Xuất kho (Outbound)
- ✅ Xuất kho (cho đơn hàng, trả hàng, chuyển kho)
- ✅ Danh sách phiếu xuất kho
- ✅ Chi tiết phiếu xuất kho

### 5. Quản lý tồn kho (Stock Balance)
- ✅ Danh sách tồn kho (theo sản phẩm)
- ✅ Tồn kho chi tiết của 1 sản phẩm
- ✅ Điều chỉnh tồn kho thủ công

### 6. Chuyển kho (Stock Transfer)
- ✅ Tạo phiếu chuyển kho/vị trí
- ✅ Danh sách phiếu chuyển kho
- ✅ Chi tiết phiếu chuyển kho

### 7. Kiểm kê (Stocktaking)
- ✅ Tạo phiếu kiểm kê
- ✅ Nhập số lượng thực tế
- ✅ Xem phiếu kiểm kê
- ✅ Xác nhận kết quả kiểm kê

## Cấu trúc dự án

```
inventory-service/
├── src/main/java/com/smartretail/inventoryservice/
│   ├── controller/           # REST Controllers
│   ├── service/             # Business Logic
│   ├── repository/          # Data Access Layer
│   ├── model/               # Entity Classes
│   ├── dto/                 # Data Transfer Objects
│   ├── exception/           # Exception Handling
│   └── InventoryServiceApplication.java
├── src/main/resources/
│   └── application.properties
├── pom.xml
└── README.md
```

## API Endpoints

### Warehouse Management
```
POST   /api/warehouses              # Tạo kho mới
GET    /api/warehouses              # Danh sách kho
GET    /api/warehouses/{id}         # Chi tiết kho
PUT    /api/warehouses/{id}         # Cập nhật kho
DELETE /api/warehouses/{id}         # Xóa kho
```

### Stock Location Management
```
POST   /api/stock-locations              # Tạo vị trí lưu trữ
GET    /api/stock-locations              # Danh sách vị trí
PUT    /api/stock-locations/{id}         # Cập nhật vị trí
DELETE /api/stock-locations/{id}         # Xóa vị trí
```

### Inventory Management
```
POST   /api/inventory/inbound/import     # Import file nhập kho
GET    /api/inventory/inbound            # Danh sách phiếu nhập
GET    /api/inventory/inbound/{id}       # Chi tiết phiếu nhập
POST   /api/inventory/outbound           # Xuất kho
GET    /api/inventory/outbound           # Danh sách phiếu xuất
GET    /api/inventory/outbound/{id}      # Chi tiết phiếu xuất
GET    /api/inventory/stock              # Danh sách tồn kho
GET    /api/inventory/stock/{productId}  # Tồn kho theo sản phẩm
PUT    /api/inventory/stock/adjust       # Điều chỉnh tồn kho
```

### Stock Transfer
```
POST   /api/inventory/transfer           # Tạo phiếu chuyển kho
GET    /api/inventory/transfer           # Danh sách phiếu chuyển
GET    /api/inventory/transfer/{id}      # Chi tiết phiếu chuyển
```

### Stocktaking
```
POST   /api/inventory/stocktaking                    # Tạo phiếu kiểm kê
PUT    /api/inventory/stocktaking/{id}/count         # Nhập số lượng thực tế
GET    /api/inventory/stocktaking/{id}               # Xem phiếu kiểm kê
PUT    /api/inventory/stocktaking/{id}/confirm       # Xác nhận kết quả
```

### Health Check
```
GET    /health              # Health check
GET    /health/ready        # Readiness check
```

## Cài đặt và chạy

### Yêu cầu hệ thống
- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Spring Boot 3.2.0

### Cấu hình database
Cập nhật `application.properties` với thông tin database của bạn:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_retail
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Chạy ứng dụng
```bash
# Build project
mvn clean install

# Chạy ứng dụng
mvn spring-boot:run
```

Ứng dụng sẽ chạy tại: `http://localhost:8084`

## Import File Excel/CSV

### Format file Excel (.xlsx)
Cột 1: ProductUnitId (ID của sản phẩm + đơn vị)
Cột 2: Quantity (Số lượng)
Cột 3: Note (Ghi chú)

### Format file CSV
```
ProductUnitId,Quantity,Note
1,100,Import from supplier
2,50,Initial stock
```

### Sử dụng API Import
```bash
curl -X POST \
  http://localhost:8084/api/inventory/inbound/import \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@inventory.xlsx' \
  -F 'warehouseId=1' \
  -F 'stockLocationId=1' \
  -F 'referenceNumber=IMP001' \
  -F 'note=Import from supplier'
```

## Tích hợp với hệ thống

Service này được thiết kế để tích hợp với:
- **Eureka Discovery Server**: Service discovery
- **Product Service**: Lấy thông tin sản phẩm
- **Order Service**: Xử lý xuất kho cho đơn hàng

## Phát triển tiếp theo

- [ ] Hoàn thiện các API còn lại
- [ ] Thêm validation và business rules
- [ ] Implement audit logging
- [ ] Thêm unit tests
- [ ] Tích hợp với notification service
- [ ] Thêm báo cáo và thống kê
- [ ] Implement caching cho performance
- [ ] Thêm security và authentication

## Liên hệ

Nếu có vấn đề hoặc câu hỏi, vui lòng liên hệ team phát triển.
