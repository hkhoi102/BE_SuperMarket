package com.smartretail.orderservice.dto;

import com.smartretail.orderservice.model.Order;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

    private Long id;
    private Long customerId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private Order.OrderStatus status;
    private Order.PaymentMethod paymentMethod;
    private Order.PaymentStatus paymentStatus;
    private Long promotionAppliedId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderDetailDto> orderDetails;

    // DTO cho tạo đơn hàng mới (customerId sẽ được lấy từ JWT token)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateOrderRequest {
        private List<OrderDetailDto.CreateOrderDetailRequest> orderDetails;
        private Long promotionAppliedId;
        private Order.PaymentMethod paymentMethod; // optional, default COD
    }

    // DTO cho cập nhật trạng thái đơn hàng
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateStatusRequest {
        private Order.OrderStatus status;
        private String note;
    }

    // DTO cho response với thông tin chi tiết
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderResponse {
        private Long id;
        private Long customerId;
        private String customerName;
        private String customerPhone;
        private String customerEmail;
        private BigDecimal totalAmount;
        private BigDecimal discountAmount;
        private Order.OrderStatus status;
        private Order.PaymentMethod paymentMethod;
        private Order.PaymentStatus paymentStatus;
        private Long promotionAppliedId;
        private String promotionName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<OrderDetailDto.OrderDetailResponse> orderDetails;
        private boolean canCancel;
        private boolean canReturn;
        private PaymentInfo paymentInfo; // for BANK_TRANSFER
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        private String qrContent;
        private String accountNumber;
        private String accountName;
        private String bankCode;
        private String transferContent;
        private String referenceId;
    }

    // DTO cho danh sách đơn hàng (thông tin tóm tắt)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderSummary {
        private Long id;
        private Long customerId;
        private String customerName;
        private BigDecimal totalAmount;
        private Order.OrderStatus status;
        private LocalDateTime createdAt;
        private int itemCount;
        private boolean canCancel;
    }
}
