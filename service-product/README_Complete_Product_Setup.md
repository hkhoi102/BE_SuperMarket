# 🛍️ Hướng dẫn Hoàn chỉnh: Tạo Sản phẩm → Set Giá → Thêm Kho

## 📋 Mục lục
1. [Tạo Danh mục & Đơn vị](#1-tạo-danh-mục--đơn-vị)
2. [Tạo Sản phẩm](#2-tạo-sản-phẩm)
3. [Set Giá cho Sản phẩm](#3-set-giá-cho-sản-phẩm)
4. [Thêm Sản phẩm vào Kho](#4-thêm-sản-phẩm-vào-kho)
5. [Test toàn bộ luồng](#5-test-toàn-bộ-luồng)

---

## 1. Tạo Danh mục & Đơn vị

### 1.1 Tạo Danh mục sản phẩm

**POST** `http://localhost:8085/api/categories`

```json
{
  "name": "Đồ uống",
  "description": "Các loại đồ uống giải khát"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Category created successfully",
  "data": {
    "id": 1,
    "name": "Đồ uống",
    "description": "Các loại đồ uống giải khát",
    "active": true
  }
}
```

### 1.2 Tạo Đơn vị tính

**POST** `http://localhost:8085/api/units`

```json
{
  "name": "Lon",
  "description": "Đơn vị lon 330ml",
  "isDefault": true
}
```

**POST** `http://localhost:8085/api/units`

```json
{
  "name": "Thùng",
  "description": "Thùng 24 lon",
  "isDefault": false
}
```

---

## 2. Tạo Sản phẩm

### 2.1 Tạo sản phẩm cơ bản

**POST** `http://localhost:8085/api/products`

```json
{
  "name": "Coca Cola",
  "description": "Nước ngọt có ga Coca Cola",
  "categoryId": 1,
  "expirationDate": "2025-12-31",
  "defaultUnitId": 1
}
```

**Response:**
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt có ga Coca Cola",
    "categoryId": 1,
    "categoryName": "Đồ uống",
    "productUnits": [
      {
        "id": 1,
        "unitId": 1,
        "unitName": "Lon",
        "conversionRate": 1,
        "currentPrice": null,
        "isDefault": true
      }
    ]
  }
}
```

**⚠️ Lưu ý:** `currentPrice = null` vì chưa set giá!

### 2.2 Thêm đơn vị tính khác

**POST** `http://localhost:8085/api/products/1/units`

```json
{
  "unitId": 2,
  "conversionRate": 24,
  "isDefault": false
}
```

**Response:**
```json
{
  "success": true,
  "message": "Product unit added successfully",
  "data": {
    "id": 2,
    "productId": 1,
    "unitId": 2,
    "unitName": "Thùng",
    "conversionRate": 24,
    "isDefault": false,
    "active": true
  }
}
```

---

## 3. Set Giá cho Sản phẩm

### 3.1 Set giá cho đơn vị Lon

**POST** `http://localhost:8085/api/products/1/prices`

```json
{
  "productUnitId": 1,
  "price": 15000.00,
  "timeStart": "2025-01-01T00:00:00",
  "timeEnd": "2025-12-31T23:59:59"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Price added successfully",
  "data": {
    "id": 1,
    "productUnitId": 1,
    "price": 15000.00,
    "timeStart": "2025-01-01T00:00:00",
    "timeEnd": "2025-12-31T23:59:59",
    "active": true
  }
}
```

### 3.2 Set giá cho đơn vị Thùng

**POST** `http://localhost:8085/api/products/1/prices`

```json
{
  "productUnitId": 2,
  "price": 300000.00,
  "timeStart": "2025-01-01T00:00:00",
  "timeEnd": "2025-12-31T23:59:59"
}
```

### 3.3 Kiểm tra sản phẩm với giá

**GET** `http://localhost:8085/api/products/1`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Coca Cola",
    "description": "Nước ngọt có ga Coca Cola",
    "categoryId": 1,
    "categoryName": "Đồ uống",
    "productUnits": [
      {
        "id": 1,
        "unitId": 1,
        "unitName": "Lon",
        "conversionRate": 1,
        "currentPrice": 15000.00,
        "priceValidFrom": "2025-01-01T00:00:00",
        "priceValidTo": "2025-12-31T23:59:59",
        "isDefault": true
      },
      {
        "id": 2,
        "unitId": 2,
        "unitName": "Thùng",
        "conversionRate": 24,
        "currentPrice": 300000.00,
        "priceValidFrom": "2025-01-01T00:00:00",
        "priceValidTo": "2025-12-31T23:59:59",
        "isDefault": false
      }
    ]
  }
}
```

---

## 4. Thêm Sản phẩm vào Kho

### 4.1 Tạo Warehouse (Kho)

**POST** `http://localhost:8085/api/warehouses`

```json
{
  "name": "Kho Trung tâm HCM",
  "address": "123 Nguyễn Huệ, Q1, TP.HCM",
  "phone": "0900000001",
  "email": "kho.hcm@smartretail.com",
  "manager": "Nguyễn Văn A"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Warehouse created successfully",
  "data": {
    "id": 1,
    "name": "Kho Trung tâm HCM",
    "address": "123 Nguyễn Huệ, Q1, TP.HCM",
    "phone": "0900000001",
    "email": "kho.hcm@smartretail.com",
    "manager": "Nguyễn Văn A",
    "active": true
  }
}
```

### 4.2 Tạo Stock Location (Vị trí lưu trữ)

**POST** `http://localhost:8085/api/warehouses/1/stock-locations`

```json
{
  "name": "Kệ A1 - Tầng 1",
  "description": "Kệ A1 dành cho đồ uống",
  "locationCode": "A1-01"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Stock location created successfully",
  "data": {
    "id": 1,
    "warehouseId": 1,
    "name": "Kệ A1 - Tầng 1",
    "description": "Kệ A1 dành cho đồ uống",
    "locationCode": "A1-01",
    "active": true
  }
}
```

### 4.3 Nhập kho sản phẩm

**POST** `http://localhost:8085/api/inventory/inbound`

```json
{
  "warehouseId": 1,
  "stockLocationId": 1,
  "referenceNumber": "NH-2025-001",
  "notes": "Nhập kho Coca Cola",
  "items": [
    {
      "productUnitId": 1,
      "quantity": 100
    },
    {
      "productUnitId": 2,
      "quantity": 5
    }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Inbound transaction created successfully",
  "data": {
    "id": 1,
    "warehouseId": 1,
    "stockLocationId": 1,
    "referenceNumber": "NH-2025-001",
    "transactionType": "INBOUND",
    "status": "COMPLETED",
    "totalItems": 2,
    "items": [
      {
        "productUnitId": 1,
        "productName": "Coca Cola",
        "unitName": "Lon",
        "quantity": 100
      },
      {
        "productUnitId": 2,
        "productName": "Coca Cola",
        "unitName": "Thùng",
        "quantity": 5
      }
    ]
  }
}
```

### 4.4 Kiểm tra tồn kho

**GET** `http://localhost:8085/api/inventory/stock`

**Response:**
```json
[
  {
    "id": 1,
    "productUnitId": 1,
    "productName": "Coca Cola",
    "unitName": "Lon",
    "warehouseId": 1,
    "warehouseName": "Kho Trung tâm HCM",
    "stockLocationId": 1,
    "stockLocationName": "Kệ A1 - Tầng 1",
    "quantity": 100,
    "reservedQuantity": 0,
    "availableQuantity": 100,
    "lastUpdated": "2025-01-27T11:00:00"
  },
  {
    "id": 2,
    "productUnitId": 2,
    "productName": "Coca Cola",
    "unitName": "Thùng",
    "warehouseId": 1,
    "warehouseName": "Kho Trung tâm HCM",
    "stockLocationId": 1,
    "stockLocationName": "Kệ A1 - Tầng 1",
    "quantity": 5,
    "reservedQuantity": 0,
    "availableQuantity": 5,
    "lastUpdated": "2025-01-27T11:00:00"
  }
]
```

---

## 5. Test toàn bộ luồng

### 5.1 Tạo sản phẩm thứ 2

**POST** `http://localhost:8085/api/products`

```json
{
  "name": "Pepsi",
  "description": "Nước ngọt có ga Pepsi",
  "categoryId": 1,
  "expirationDate": "2025-12-31",
  "defaultUnitId": 1
}
```

### 5.2 Set giá cho Pepsi

**POST** `http://localhost:8085/api/products/2/prices`

```json
{
  "productUnitId": 3,
  "price": 14000.00,
  "timeStart": "2025-01-01T00:00:00",
  "timeEnd": "2025-12-31T23:59:59"
}
```

### 5.3 Thêm Pepsi vào kho

**POST** `http://localhost:8085/api/inventory/inbound`

```json
{
  "warehouseId": 1,
  "stockLocationId": 1,
  "referenceNumber": "NH-2025-002",
  "notes": "Nhập kho Pepsi",
  "items": [
    {
      "productUnitId": 3,
      "quantity": 80
    }
  ]
}
```

### 5.4 Kiểm tra tồn kho tổng quan

**GET** `http://localhost:8085/api/inventory/stock`

**Response:**
```json
[
  {
    "id": 1,
    "productUnitId": 1,
    "productName": "Coca Cola",
    "unitName": "Lon",
    "quantity": 100,
    "availableQuantity": 100
  },
  {
    "id": 2,
    "productUnitId": 2,
    "productName": "Coca Cola",
    "unitName": "Thùng",
    "quantity": 5,
    "availableQuantity": 5
  },
  {
    "id": 3,
    "productUnitId": 3,
    "productName": "Pepsi",
    "unitName": "Lon",
    "quantity": 80,
    "availableQuantity": 80
  }
]
```

---

## 📊 Checklist hoàn chỉnh

- [ ] ✅ Tạo danh mục sản phẩm
- [ ] ✅ Tạo đơn vị tính (Lon, Thùng)
- [ ] ✅ Tạo sản phẩm Coca Cola
- [ ] ✅ Thêm đơn vị Thùng cho Coca Cola
- [ ] ✅ Set giá cho Coca Cola Lon (15,000 VND)
- [ ] ✅ Set giá cho Coca Cola Thùng (300,000 VND)
- [ ] ✅ Tạo Warehouse
- [ ] ✅ Tạo Stock Location
- [ ] ✅ Nhập 100 Lon Coca Cola vào kho
- [ ] ✅ Nhập 5 Thùng Coca Cola vào kho
- [ ] ✅ Tạo sản phẩm Pepsi
- [ ] ✅ Set giá cho Pepsi (14,000 VND)
- [ ] ✅ Nhập 80 Lon Pepsi vào kho
- [ ] ✅ Kiểm tra tồn kho tổng quan

---

## 🎯 Kết quả cuối cùng

Sau khi hoàn thành tất cả các bước, bạn sẽ có:

1. **2 sản phẩm** với giá đã set
2. **Tồn kho** đầy đủ trong warehouse
3. **Sẵn sàng** để test Order Service
4. **Dữ liệu** hoàn chỉnh để test toàn bộ hệ thống

**Bây giờ bạn có thể test Order Service với sản phẩm đã có giá và tồn kho!** 🚀
