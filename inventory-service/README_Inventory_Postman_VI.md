## Hướng dẫn test Postman cho Inventory Service (Tiếng Việt)

Base URL (qua API Gateway): `http://localhost:8080`

Chuẩn bị
- Có sẵn `productUnitId` từ product-service.
- Tạo trước 1 `warehouse` và 1 `stockLocation`.

Biến mẫu
- `warehouseId = 1`
- `stockLocationId = 1`
- `productUnitId = 1`

---

### 1) Warehouse (Kho)
Tạo kho
```
POST /api/warehouses
{
  "name": "Kho A", "address": "HCM", "phone": "0900000000",
  "email": "khoa@example.com", "manager": "Admin", "active": true
}
```
Danh sách / Chi tiết / Cập nhật / Xóa
```
GET /api/warehouses
GET /api/warehouses/{warehouseId}
PUT /api/warehouses/{warehouseId}
DELETE /api/warehouses/{warehouseId}
```

---

### 2) Stock Location (Vị trí kho)
Tạo vị trí
```
POST /api/stock-locations
{
  "name": "Kệ 1", "description": "Tầng 1",
  "warehouseId": 1, "active": true
}
```
Danh sách / Chi tiết / Cập nhật / Xóa
```
GET /api/stock-locations?warehouseId=1
GET /api/stock-locations/{stockLocationId}
PUT /api/stock-locations/{stockLocationId}
DELETE /api/stock-locations/{stockLocationId}
```

---

### 3) Giao dịch kho tổng quát (Transactions)
`transactionType` bắt buộc: `IMPORT | EXPORT | ADJUST | TRANSFER`.
```
POST /api/inventory/transactions
{
  "transactionType": "IMPORT",
  "quantity": 50,
  "transactionDate": "2025-08-25T10:00:00",
  "note": "Nhập kho",
  "referenceNumber": "NK-001",
  "productUnitId": 1,
  "stockLocationId": 1,
  "warehouseId": 1
}
```
Truy vấn / Chi tiết / Cập nhật / Xóa
```
GET /api/inventory/transactions
GET /api/inventory/transactions?transactionType=IMPORT
GET /api/inventory/transactions?warehouseId=1
GET /api/inventory/transactions?stockLocationId=1
GET /api/inventory/transactions/{id}
PUT /api/inventory/transactions/{id}
DELETE /api/inventory/transactions/{id}
```

---

### 4) Nhập kho (Inbound)
Nhập thủ công (service tự set `IMPORT`)
```
POST /api/inventory/inbound/process
{
  "quantity": 100,
  "transactionDate": "2025-08-25T10:30:00",
  "note": "Nhập test",
  "referenceNumber": "NK-TEST-001",
  "productUnitId": 1, "stockLocationId": 1, "warehouseId": 1
}
```
Nhập từ Excel/CSV
```
GET  /api/inventory/inbound/sample.xlsx   (tải file mẫu)

POST /api/inventory/inbound/import       (Body = form-data)
  - file: chọn .xlsx/.csv
  - warehouseId: 1
  - stockLocationId: 1
  - referenceNumber: NK-IMPORT-001
  - note: Import file
```
Danh sách / Chi tiết
```
GET /api/inventory/inbound
GET /api/inventory/inbound/{id}
```

---

### 5) Xuất kho (Outbound)
```
POST /api/inventory/outbound
{
  "quantity": 20,
  "transactionDate": "2025-08-25T11:00:00",
  "note": "Xuất bán",
  "referenceNumber": "XK-TEST-001",
  "productUnitId": 1, "stockLocationId": 1, "warehouseId": 1
}
```
```
GET /api/inventory/outbound
GET /api/inventory/outbound/{id}
```
Lưu ý: kiểm tra tồn theo bộ 3 (productUnitId, stockLocationId, warehouseId). Nếu không đủ sẽ trả lỗi "Insufficient stock".

---

### 6) Tồn kho (Stock Balance)
Truy vấn
```
GET /api/inventory/stock
GET /api/inventory/stock?productUnitId=1
GET /api/inventory/stock?warehouseId=1
GET /api/inventory/stock?stockLocationId=1
GET /api/inventory/stock/1
```
Cập nhật 1 dòng tồn (override — ít dùng)
```
PUT /api/inventory/stock/{stockBalanceId}
{ "quantity": 120, "reservedQuantity": 0, "availableQuantity": 120 }
```
Điều chỉnh về số cụ thể (tạo giao dịch ADJUST)
```
POST /api/inventory/stock/adjust
{
  "productUnitId": 1, "warehouseId": 1, "stockLocationId": 1,
  "newQuantity": 120,
  "reason": "Điều chỉnh kiểm kê",
  "referenceNumber": "DK-001",
  "note": "Chênh lệch +20"
}
```

---

### 7) Chuyển kho (Transfer)
```
POST /api/inventory/transfer
{
  "transactionType": "TRANSFER",
  "quantity": 10,
  "transactionDate": "2025-08-25T12:00:00",
  "note": "Chuyển kho",
  "referenceNumber": "CK-001",
  "productUnitId": 1, "stockLocationId": 1, "warehouseId": 1
}
GET /api/inventory/transfer
GET /api/inventory/transfer/{id}
```

---

### 8) Kiểm kê (Stocktaking) – Xem trước & Xác nhận
Xem trước (không thay đổi tồn; trả chênh lệch và gợi ý)
```
POST /api/inventory/stocktaking
{
  "productUnitId": 1,
  "warehouseId": 1,
  "stockLocationId": 1,
  "newQuantity": 95,
  "reason": "Kiểm kê định kỳ",
  "referenceNumber": "KK-2025-001",
  "note": "Đếm lần 1"
}
```
Phản hồi gồm: `currentQuantity`, `countedQuantity`, `difference = counted - current`, `suggestedAction` (`IMPORT/EXPORT/NONE`).

Xác nhận (áp tồn đúng số thực)
```
PUT /api/inventory/stocktaking/{id}/confirm
{
  "productUnitId": 1,
  "warehouseId": 1,
  "stockLocationId": 1,
  "newQuantity": 95,
  "reason": "Xác nhận",
  "referenceNumber": "KK-2025-001",
  "note": "Chốt"
}
```
Quy tắc:
- difference > 0 → IMPORT đúng phần chênh lệch (tăng lên bằng số đếm)
- difference < 0 → EXPORT đúng phần chênh lệch (giảm xuống bằng số đếm)
- difference = 0 → tạo giao dịch ADJUST để lưu lịch sử (không đổi tồn)

Kiểm tra lại
```
GET /api/inventory/stock?productUnitId=1
GET /api/inventory/transactions?transactionType=IMPORT
GET /api/inventory/transactions?transactionType=EXPORT
GET /api/inventory/transactions?transactionType=ADJUST
```

---

### 9) Lỗi thường gặp & Mẹo
- 404 qua Gateway: kiểm tra route đã include `/api/warehouses/**, /api/stock-locations/**, /api/inventory/**`.
- "Insufficient stock": không đủ `availableQuantity` tại đúng (productUnitId, stockLocationId, warehouseId).
- Ghi chú tiếng Việt: đảm bảo DB/cột dùng `utf8mb4` và JDBC URL có `useUnicode=true&characterEncoding=utf8&connectionCollation=utf8mb4_unicode_ci`.

---

### 10) Quy trình tổng hợp gợi ý
1) Tạo Warehouse & StockLocation
2) Nhập 100 → kiểm tra tồn
3) Xuất 20 → kiểm tra tồn
4) Kiểm kê: preview 95 → confirm → kiểm tra tồn = 95
5) Import từ file → kiểm tra tồn tăng tương ứng


