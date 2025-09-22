# 🚫 Hướng dẫn Product Service - Không có Giá ban đầu

## 📋 Thay đổi chính

**Product Service đã được cập nhật để BỎ giá ban đầu (initialPrice) và chỉ sử dụng giá được set theo thời gian.**

### ✅ Những gì đã thay đổi:

1. **ProductDto**: Bỏ field `initialPrice`
2. **ProductUnitDto**: Bỏ field `initialPrice`
3. **ProductController**: Bỏ parameter `initialPrice` trong API tạo sản phẩm
4. **ProductService**: Bỏ logic tạo giá ban đầu khi tạo sản phẩm
5. **ProductUnitService**: Bỏ logic tạo giá ban đầu khi thêm đơn vị

---

## 🛠️ Luồng tạo sản phẩm mới

### Bước 1: Tạo sản phẩm (không có giá)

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

**⚠️ Lưu ý:** `currentPrice` = `null` vì chưa có giá!

### Bước 2: Thêm đơn vị tính (không có giá)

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

### Bước 3: Set giá cho từng đơn vị

**POST** `http://localhost:8085/api/products/1/prices`

```json
{
  "productUnitId": 1,
  "price": 15000.00,
  "timeStart": "2025-01-01T00:00:00",
  "timeEnd": "2025-12-31T23:59:59"
}
```

**POST** `http://localhost:8085/api/products/1/prices`

```json
{
  "productUnitId": 2,
  "price": 300000.00,
  "timeStart": "2025-01-01T00:00:00",
  "timeEnd": "2025-12-31T23:59:59"
}
```

### Bước 4: Kiểm tra sản phẩm với giá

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

## 🔄 Luồng tạo sản phẩm với ảnh (không có giá)

**POST** `http://localhost:8085/api/products/with-image`

**Form Data:**
- `name`: "Pepsi"
- `description`: "Nước ngọt có ga Pepsi"
- `categoryId`: 1
- `expirationDate`: "2025-12-31"
- `defaultUnitId`: 1
- `image`: [file]

**Response:** Tương tự như trên, nhưng có thêm `imageUrl`

---

## ⚠️ Lưu ý quan trọng

### 1. **Sản phẩm mới không có giá**
- Khi tạo sản phẩm, `currentPrice` sẽ là `null`
- Cần set giá riêng qua PriceController

### 2. **Order Service sẽ báo lỗi nếu không có giá**
- Khi tạo order với sản phẩm chưa có giá, sẽ có lỗi
- Cần đảm bảo set giá trước khi tạo order

### 3. **Luồng khuyến mãi vẫn hoạt động bình thường**
- Promotion Service vẫn hoạt động với giá được set theo thời gian
- Không ảnh hưởng đến logic khuyến mãi

---

## 🧪 Test Cases

### Test Case 1: Tạo sản phẩm và set giá
```
1. Tạo sản phẩm → currentPrice = null
2. Set giá cho đơn vị 1 → currentPrice = 15000
3. Set giá cho đơn vị 2 → currentPrice = 300000
4. Xem sản phẩm → có đầy đủ giá
```

### Test Case 2: Tạo order với sản phẩm chưa có giá
```
1. Tạo sản phẩm (không set giá)
2. Tạo order với sản phẩm này
3. Expected: Lỗi "Product has no current price"
```

### Test Case 3: Tạo order với sản phẩm có giá
```
1. Tạo sản phẩm
2. Set giá cho sản phẩm
3. Tạo order với sản phẩm này
4. Expected: Order tạo thành công với giá đúng
```

---

## 📊 So sánh trước và sau

| Trước | Sau |
|-------|-----|
| Tạo sản phẩm + giá ban đầu | Tạo sản phẩm (không có giá) |
| `initialPrice` trong DTO | Bỏ `initialPrice` |
| Tự động tạo giá mặc định | Phải set giá riêng |
| Có thể có giá 0 | Không có giá = null |
| Order có thể dùng giá 0 | Order báo lỗi nếu null |

---

## ✅ Kết luận

**Product Service đã được cập nhật thành công để bỏ giá ban đầu. Giờ đây:**

1. ✅ Tạo sản phẩm không tự động tạo giá
2. ✅ Phải set giá riêng qua PriceController
3. ✅ Giá được quản lý hoàn toàn theo thời gian
4. ✅ Order Service sẽ kiểm tra giá trước khi tạo order
5. ✅ Không còn giá 0 mặc định gây nhầm lẫn

**Lưu ý:** Cần đảm bảo set giá cho tất cả sản phẩm trước khi test Order Service!
