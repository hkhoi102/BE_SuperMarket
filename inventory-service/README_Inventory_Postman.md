## Inventory Service – Postman Testing Guide

Base URL (through API Gateway): `http://localhost:8080`

Prerequisites
- Have at least one `productUnitId` from product-service.
- Create one `warehouse` and one `stockLocation` first; keep their IDs for later tests.

Quick variables (example)
- `warehouseId = 1`
- `stockLocationId = 1`
- `productUnitId = 1`

---

### 1) Warehouse APIs

Create
```
POST /api/warehouses
Content-Type: application/json
{
  "name": "Kho A", "address": "HCM", "phone": "0900000000",
  "email": "khoa@example.com", "manager": "Admin", "active": true
}
```

List / Detail / Update / Delete
```
GET    /api/warehouses
GET    /api/warehouses/{warehouseId}
PUT    /api/warehouses/{warehouseId}   (body like create)
DELETE /api/warehouses/{warehouseId}
```

---

### 2) Stock Location APIs

Create
```
POST /api/stock-locations
Content-Type: application/json
{
  "name": "Kệ 1", "description": "Tầng 1",
  "warehouseId": 1, "active": true
}
```

List / Detail / Update / Delete
```
GET    /api/stock-locations?warehouseId=1
GET    /api/stock-locations/{stockLocationId}
PUT    /api/stock-locations/{stockLocationId}
DELETE /api/stock-locations/{stockLocationId}
```

---

### 3) Inventory Transactions (generic)
Use this when you want full control. `transactionType` is required: `IMPORT | EXPORT | ADJUST | TRANSFER`.

Create transaction
```
POST /api/inventory/transactions
Content-Type: application/json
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

Query / Detail / Update / Delete
```
GET    /api/inventory/transactions
GET    /api/inventory/transactions?transactionType=IMPORT
GET    /api/inventory/transactions?warehouseId=1
GET    /api/inventory/transactions?stockLocationId=1
GET    /api/inventory/transactions/{id}
PUT    /api/inventory/transactions/{id}
DELETE /api/inventory/transactions/{id}
```

---

### 4) Inbound (Nhập kho)

Manual import (service auto-sets `IMPORT`)
```
POST /api/inventory/inbound/process
Content-Type: application/json
{
  "quantity": 100,
  "transactionDate": "2025-08-25T10:30:00",
  "note": "Nhập test",
  "referenceNumber": "NK-TEST-001",
  "productUnitId": 1, "stockLocationId": 1, "warehouseId": 1
}
```

Import from Excel/CSV
```
GET  /api/inventory/inbound/sample.xlsx      (download sample file)

POST /api/inventory/inbound/import          (Body = form-data)
  - file: [choose .xlsx/.csv]
  - warehouseId: 1
  - stockLocationId: 1
  - referenceNumber: NK-IMPORT-001
  - note: Import file
```

List / Detail
```
GET /api/inventory/inbound
GET /api/inventory/inbound/{id}
```

---

### 5) Outbound (Xuất kho)
```
POST /api/inventory/outbound
Content-Type: application/json
{
  "quantity": 20,
  "transactionDate": "2025-08-25T11:00:00",
  "note": "Xuất bán",
  "referenceNumber": "XK-TEST-001",
  "productUnitId": 1, "stockLocationId": 1, "warehouseId": 1
}
```
List / Detail
```
GET /api/inventory/outbound
GET /api/inventory/outbound/{id}
```

Note: service checks stock by (productUnitId, stockLocationId, warehouseId). If not enough, returns "Insufficient stock".

---

### 6) Stock Balance (Tồn kho)

Queries
```
GET /api/inventory/stock
GET /api/inventory/stock?productUnitId=1
GET /api/inventory/stock?warehouseId=1
GET /api/inventory/stock?stockLocationId=1
GET /api/inventory/stock/1               (by product)
```

Update one row manually (override)
```
PUT /api/inventory/stock/{stockBalanceId}
Content-Type: application/json
{ "quantity": 120, "reservedQuantity": 0, "availableQuantity": 120 }
```

Adjust to a specific quantity (creates ADJUST transaction)
```
POST /api/inventory/stock/adjust
Content-Type: application/json
{
  "productUnitId": 1, "warehouseId": 1, "stockLocationId": 1,
  "newQuantity": 120,
  "reason": "Điều chỉnh kiểm kê",
  "referenceNumber": "DK-001",
  "note": "Chênh lệch +20"
}
```

---

### 7) Stock Transfer (Chuyển kho)
```
POST /api/inventory/transfer
Content-Type: application/json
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

### 8) Stocktaking (Kiểm kê) – Preview & Confirm

Preview (no stock change) – returns difference and suggestion
```
POST /api/inventory/stocktaking
Content-Type: application/json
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
Response fields
- `currentQuantity`: quantity in DB now
- `countedQuantity`: the counted quantity
- `difference = counted - current`
- `suggestedAction`: `IMPORT` if difference > 0, `EXPORT` if difference < 0, `NONE` if 0

Confirm (apply to stock)
```
PUT /api/inventory/stocktaking/{id}/confirm
Content-Type: application/json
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
Behavior on confirm
- difference > 0 → IMPORT `difference` (stock increases to counted)
- difference < 0 → EXPORT `abs(difference)` (stock decreases to counted)
- difference = 0 → create ADJUST transaction (history only, stock unchanged)

POST - /api/inventory/transfer/process CHuyển từ kho A -đến kho B
{
  "productUnitId": 1,
  "sourceWarehouseId": 1,
  "sourceStockLocationId": 1,
  "destinationWarehouseId": 2,
  "destinationStockLocationId": 3,
  "quantity": 10,
  "transactionDate": "2025-08-25T10:00:00",
  "referenceNumber": "TRF-0001",
  "note": "Chuyển kho A -> B"
}

Verify
```
GET /api/inventory/stock?productUnitId=1
GET /api/inventory/transactions?transactionType=IMPORT
GET /api/inventory/transactions?transactionType=EXPORT
GET /api/inventory/transactions?transactionType=ADJUST
```

---

### 9) Common Errors & Tips
- 404 via Gateway: ensure routes include `/api/warehouses/**, /api/stock-locations/**, /api/inventory/**`.
- "Insufficient stock": not enough `availableQuantity` for that (productUnitId, stockLocationId, warehouseId).
- Unicode notes (Vietnamese) need MySQL utf8mb4 on DB/table/column and JDBC `useUnicode=true&characterEncoding=utf8&connectionCollation=utf8mb4_unicode_ci`.

---

### 10) Suggested End-to-End Flow
1) Create Warehouse & StockLocation
2) Inbound 100 → verify stock
3) Outbound 20 → verify stock
4) Stocktaking preview (e.g., 95) → confirm → verify stock = 95
5) Import from file → verify stock increases accordingly


