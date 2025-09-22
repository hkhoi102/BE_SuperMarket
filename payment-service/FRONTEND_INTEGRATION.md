# Frontend Integration Guide - Payment Service

## Luồng thanh toán mới (Không gọi API từ Payment Service)

### 1. Tạo đơn hàng với thanh toán chuyển khoản
```javascript
// Frontend gọi Order Service
const createOrder = async (orderData) => {
  const response = await fetch('/api/orders', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      orderDetails: orderData.orderDetails,
      paymentMethod: 'BANK_TRANSFER'
    })
  });

  const result = await response.json();

  if (result.success && result.data.paymentInfo) {
    // Hiển thị thông tin thanh toán cho khách hàng
    displayPaymentInfo(result.data.paymentInfo);

    // Bắt đầu polling để kiểm tra trạng thái thanh toán
    startPaymentStatusPolling(result.data.id);
  }

  return result;
};
```

### 2. Hiển thị thông tin thanh toán
```javascript
const displayPaymentInfo = (paymentInfo) => {
  // Hiển thị QR code hoặc thông tin chuyển khoản
  document.getElementById('qr-code').src = paymentInfo.qrContent;
  document.getElementById('account-number').textContent = paymentInfo.accountNumber;
  document.getElementById('account-name').textContent = paymentInfo.accountName;
  document.getElementById('transfer-content').textContent = paymentInfo.transferContent;
  document.getElementById('amount').textContent = formatCurrency(paymentInfo.amount);
};
```

### 3. Polling kiểm tra trạng thái thanh toán
```javascript
const startPaymentStatusPolling = (orderId) => {
  const pollInterval = setInterval(async () => {
    try {
      // Gọi Order Service để kiểm tra trạng thái thanh toán
      const response = await fetch(`/api/orders/${orderId}/payment-status`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      const result = await response.json();

      if (result.success) {
        if (result.paymentStatus === 'PAID') {
          // Thanh toán thành công
          clearInterval(pollInterval);
          showPaymentSuccess();
        } else if (result.paymentStatus === 'UNPAID') {
          // Vẫn chờ thanh toán
          console.log('Waiting for payment...');
        }
      }
    } catch (error) {
      console.error('Error checking payment status:', error);
    }
  }, 5000); // Kiểm tra mỗi 5 giây

  // Dừng polling sau 30 phút
  setTimeout(() => {
    clearInterval(pollInterval);
    showPaymentTimeout();
  }, 30 * 60 * 1000);
};
```

### 4. Cập nhật trạng thái thanh toán (khi cần)
```javascript
const updatePaymentStatus = async (orderId) => {
  try {
    const response = await fetch(`/api/orders/${orderId}/payment-status`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        paymentStatus: 'PAID'
      })
    });

    const result = await response.json();

    if (result.success) {
      console.log('Payment status updated successfully');
      return true;
    } else {
      console.error('Failed to update payment status:', result.message);
      return false;
    }
  } catch (error) {
    console.error('Error updating payment status:', error);
    return false;
  }
};
```

## API Endpoints cần sử dụng

### Order Service
- `GET /api/orders/{id}/payment-status` - Kiểm tra trạng thái thanh toán
- `PUT /api/orders/{id}/payment-status` - Cập nhật trạng thái thanh toán

### Payment Service (chỉ để tạo ý định thanh toán)
- `POST /api/payments/sepay/intent` - Tạo ý định thanh toán
- `GET /api/payments/health` - Health check

## Lợi ích của cách tiếp cận này

1. **Đơn giản hóa**: Không cần xử lý lỗi từ Payment Service gọi Order Service
2. **Tin cậy**: Frontend có thể kiểm tra và cập nhật trạng thái trực tiếp
3. **Linh hoạt**: Có thể thêm logic xử lý phức tạp ở Frontend
4. **Dễ debug**: Dễ dàng theo dõi và xử lý lỗi

## Lưu ý

- Webhook từ SePay vẫn được nhận bởi Payment Service nhưng chỉ log thông tin
- Frontend chịu trách nhiệm kiểm tra và cập nhật trạng thái thanh toán
- Có thể sử dụng polling hoặc WebSocket để cập nhật real-time
- Nên có timeout để tránh polling vô hạn
