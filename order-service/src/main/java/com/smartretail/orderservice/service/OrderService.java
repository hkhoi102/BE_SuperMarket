package com.smartretail.orderservice.service;

import com.smartretail.orderservice.dto.OrderDto;
import com.smartretail.orderservice.dto.OrderDetailDto;
import com.smartretail.orderservice.model.Order;
import com.smartretail.orderservice.model.OrderDetail;
import com.smartretail.orderservice.repository.OrderRepository;
import com.smartretail.orderservice.repository.OrderDetailRepository;
import com.smartretail.orderservice.client.ProductServiceClient;
import com.smartretail.orderservice.client.PromotionServiceClient;
import com.smartretail.orderservice.client.InventoryServiceClient;
import com.smartretail.orderservice.client.PaymentServiceClient;
import com.smartretail.orderservice.client.CustomerServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private OrderDetailService orderDetailService;

    @Autowired
    private ProductServiceClient productServiceClient;

    @Autowired
    private PromotionServiceClient promotionServiceClient;

    @Autowired
    private InventoryServiceClient inventoryServiceClient;

    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private PaymentServiceClient paymentServiceClient;

    // Tạo đơn hàng mới với token
    public OrderDto.OrderResponse createOrder(OrderDto.CreateOrderRequest request, String authHeader) {
        // Lấy customer ID từ token
        Long customerId = customerInfoService.getCustomerIdFromToken(authHeader);

        // Tạo order
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setStatus(Order.OrderStatus.PENDING);
        // Payment: default COD if not provided
        Order.PaymentMethod pm = request.getPaymentMethod() != null ? request.getPaymentMethod() : Order.PaymentMethod.COD;
        order.setPaymentMethod(pm);
        order.setPaymentStatus(Order.PaymentStatus.UNPAID);
        order.setPromotionAppliedId(request.getPromotionAppliedId());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        // Tính tổng tiền và chuẩn bị data tính khuyến mãi
        BigDecimal totalAmount = BigDecimal.ZERO;
        java.util.List<Map<String, Object>> promoProducts = new java.util.ArrayList<>();
        for (OrderDetailDto.CreateOrderDetailRequest detailRequest : request.getOrderDetails()) {
            Map<String, Object> productInfo = getProductInfo(detailRequest.getProductUnitId(), authHeader);

            Object priceObj = productInfo.get("price");
            BigDecimal unitPrice = priceObj == null ? BigDecimal.ZERO : new BigDecimal(priceObj.toString());
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(detailRequest.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            // Lấy thêm productId và categoryId để tính khuyến mãi
            Long productId = ((Number) productInfo.get("productId")).longValue();
            Long categoryId = null;
            try {
                Map<String, Object> product = productServiceClient.getProductById(productId, authHeader);
                if (product != null && product.containsKey("data")) {
                    Map<String, Object> pd = (Map<String, Object>) product.get("data");
                    if (pd.get("categoryId") != null) {
                        categoryId = ((Number) pd.get("categoryId")).longValue();
                    }
                }
            } catch (Exception ignore) {}

            Map<String, Object> promoItem = new java.util.HashMap<>();
            promoItem.put("productId", productId);
            promoItem.put("categoryId", categoryId);
            promoItem.put("quantity", detailRequest.getQuantity());
            promoItem.put("unitPrice", unitPrice);
            promoProducts.add(promoItem);
        }

        // Lưu order tạm với tổng trước khuyến mãi
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Tạo order details
        for (OrderDetailDto.CreateOrderDetailRequest detailRequest : request.getOrderDetails()) {
            Map<String, Object> productInfo = getProductInfo(detailRequest.getProductUnitId(), authHeader);

            // Kiểm tra và lấy giá an toàn
            Object priceObj = productInfo.get("price");
            BigDecimal unitPrice;
            if (priceObj == null) {
                System.out.println("WARNING: Price not found for product unit: " + detailRequest.getProductUnitId() + ", using default price 0");
                unitPrice = BigDecimal.ZERO; // Giá mặc định
            } else {
                unitPrice = new BigDecimal(priceObj.toString());
                System.out.println("DEBUG: Found price = " + unitPrice + " for productUnitId = " + detailRequest.getProductUnitId());
            }

            OrderDetail orderDetail = new OrderDetail(
                savedOrder.getId(),
                detailRequest.getProductUnitId(),
                detailRequest.getQuantity(),
                unitPrice
            );
            orderDetailRepository.save(orderDetail);
        }

        // Sau khi có danh sách chi tiết, tính khuyến mãi theo sản phẩm/đơn và cập nhật tổng
        try {
            recalculateOrderPromotion(savedOrder.getId(), authHeader);
        } catch (Exception e) {
            System.err.println("Promotion recalculation after create failed: " + e.getMessage());
        }

        // Nếu phương thức thanh toán là BANK_TRANSFER, tạo intent qua payment-service
        if (order.getPaymentMethod() == Order.PaymentMethod.BANK_TRANSFER) {
            try {
                Map<String, Object> intentReq = new HashMap<>();
                intentReq.put("orderId", savedOrder.getId());
                intentReq.put("amount", savedOrder.getTotalAmount());
                intentReq.put("description", "Thanh toan don hang #" + savedOrder.getId());
                intentReq.put("bankCode", "ACB");
                Map<String, Object> intentResp = paymentServiceClient.createSepayIntent(intentReq);

                // Đính kèm paymentInfo vào response
                OrderDto.OrderResponse resp = orderRepository.findById(savedOrder.getId()).map(this::convertToOrderResponse).orElseGet(() -> convertToOrderResponse(savedOrder));
                OrderDto.PaymentInfo pi = new OrderDto.PaymentInfo();
                Map<String, Object> data = intentResp;
                Object qr = data.get("qrContent");
                Object acc = data.get("accountNumber");
                Object accName = data.get("accountName");
                Object bank = data.get("bankCode");
                Object content = data.get("transferContent");
                Object ref = data.get("referenceId");
                pi.setQrContent(qr != null ? qr.toString() : null);
                pi.setAccountNumber(acc != null ? acc.toString() : null);
                pi.setAccountName(accName != null ? accName.toString() : null);
                pi.setBankCode(bank != null ? bank.toString() : null);
                pi.setTransferContent(content != null ? content.toString() : null);
                pi.setReferenceId(ref != null ? ref.toString() : null);
                resp.setPaymentInfo(pi);
                return resp;
            } catch (Exception e) {
                System.err.println("Failed to create bank transfer intent: " + e.getMessage());
            }
        }

        // Trả về bản cập nhật mới nhất
        return orderRepository.findById(savedOrder.getId()).map(this::convertToOrderResponse).orElseGet(() -> convertToOrderResponse(savedOrder));
    }

    // Lấy danh sách đơn hàng
    public Page<OrderDto.OrderSummary> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(this::convertToOrderSummary);
    }

    // Lấy đơn hàng theo ID
    public Optional<OrderDto.OrderResponse> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(this::convertToOrderResponse);
    }

    // Lấy đơn hàng theo customer ID
    public Page<OrderDto.OrderSummary> getOrdersByCustomerId(Long customerId, Pageable pageable) {
        Page<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
        return orders.map(this::convertToOrderSummary);
    }

    // Lấy đơn hàng theo trạng thái
    public Page<OrderDto.OrderSummary> getOrdersByStatus(Order.OrderStatus status, Pageable pageable) {
        Page<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        return orders.map(this::convertToOrderSummary);
    }

    // Cập nhật trạng thái đơn hàng
    public Optional<OrderDto.OrderResponse> updateOrderStatus(Long id, OrderDto.UpdateStatusRequest request) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(request.getStatus());
                    order.setUpdatedAt(LocalDateTime.now());
                    Order savedOrder = orderRepository.save(order);
                    return convertToOrderResponse(savedOrder);
                });
    }

    // Hủy đơn hàng
    public boolean cancelOrder(Long id) {
        Optional<Order> orderOpt = orderRepository.findCancellableOrder(id);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            return true;
        }
        return false;
    }

    // Xóa đơn hàng (soft delete)
    public boolean deleteOrder(Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            // Chỉ cho phép xóa đơn hàng đã hủy
            if (order.getStatus() == Order.OrderStatus.CANCELLED) {
                orderRepository.delete(order);
                return true;
            }
        }
        return false;
    }

    // Thêm sản phẩm vào đơn hàng
    public Optional<OrderDetailDto.OrderDetailResponse> addProductToOrder(Long orderId, OrderDetailDto.AddProductRequest request, String authHeader) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent() && orderOpt.get().getStatus() == Order.OrderStatus.PENDING) {
            Optional<OrderDetailDto.OrderDetailResponse> resp = orderDetailService.addProductToOrder(orderId, request, authHeader);
            if (resp.isPresent()) {
                // Recalculate bill-level promotion after adding item
                recalculateOrderPromotion(orderId, authHeader);
            }
            return resp;
        }
        return Optional.empty();
    }

    // Cập nhật số lượng sản phẩm trong đơn hàng
    public Optional<OrderDetailDto.OrderDetailResponse> updateOrderDetailQuantity(Long orderId, Long detailId, OrderDetailDto.UpdateQuantityRequest request, String authHeader) {
        Optional<OrderDetailDto.OrderDetailResponse> resp = orderDetailService.updateQuantity(orderId, detailId, request);
        // Recalculate promotion for the order total
        recalculateOrderPromotion(orderId, authHeader);
        return resp;
    }

    // Xóa sản phẩm khỏi đơn hàng
    public boolean removeProductFromOrder(Long orderId, Long detailId, String authHeader) {
        boolean removed = orderDetailService.removeProductFromOrder(orderId, detailId);
        if (removed) {
            recalculateOrderPromotion(orderId, authHeader);
        }
        return removed;
    }

    // Lấy danh sách sản phẩm trong đơn hàng
    public List<OrderDetailDto.OrderDetailResponse> getOrderDetails(Long orderId) {
        return orderDetailService.getOrderDetails(orderId);
    }

    // Kiểm tra có thể hủy đơn hàng không
    public boolean canCancelOrder(Long id) {
        return orderRepository.findCancellableOrder(id).isPresent();
    }

    // Kiểm tra có thể trả hàng không
    public boolean canReturnOrder(Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            return order.getStatus() == Order.OrderStatus.COMPLETED;
        }
        return false;
    }

    // Convert Order to OrderResponse
    private OrderDto.OrderResponse convertToOrderResponse(Order order) {
        OrderDto.OrderResponse response = new OrderDto.OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setTotalAmount(order.getTotalAmount());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setStatus(order.getStatus());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setPromotionAppliedId(order.getPromotionAppliedId());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setCanCancel(canCancelOrder(order.getId()));
        response.setCanReturn(canReturnOrder(order.getId()));

        // Lấy order details
        List<OrderDetailDto.OrderDetailResponse> orderDetails = getOrderDetails(order.getId());
        response.setOrderDetails(orderDetails);

        return response;
    }

    // Recalculate promotion for an existing order based on current items
    private void recalculateOrderPromotion(Long orderId, String authHeader) {
        try {
            List<OrderDetail> orderDetails = orderDetailRepository.findByOrderIdOrderById(orderId);
            if (orderDetails.isEmpty()) {
                // If no items, set total to 0
                orderRepository.findById(orderId).ifPresent(o -> { o.setTotalAmount(BigDecimal.ZERO); orderRepository.save(o); });
                return;
            }

            // Tính tổng bill từ subtotal của order_details, không phụ thuộc Product Service
            BigDecimal total = BigDecimal.ZERO;
            for (OrderDetail d : orderDetails) {
                BigDecimal lineSubtotal = d.getSubtotal() != null
                        ? d.getSubtotal()
                        : d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity()));
                total = total.add(lineSubtotal);
            }

            // Tính khuyến mãi theo sản phẩm/đơn (bao gồm cả bill-level trong promotion-service)
            java.util.List<Map<String, Object>> promoProducts = new java.util.ArrayList<>();
            for (OrderDetail d : orderDetails) {
                // Lấy productId và categoryId từ Product Service, không gọi API giá
                Map<String, Object> unitResp = productServiceClient.getProductUnitById(1L, d.getProductUnitId(), authHeader);
                Long productId = null;
                Long categoryId = null;
                if (unitResp != null && unitResp.containsKey("data")) {
                    Map<String, Object> unitData = (Map<String, Object>) unitResp.get("data");
                    Object pid = unitData.get("productId");
                    if (pid != null) {
                        productId = ((Number) pid).longValue();
                        try {
                            Map<String, Object> product = productServiceClient.getProductById(productId, authHeader);
                            if (product != null && product.containsKey("data")) {
                                Map<String, Object> pd = (Map<String, Object>) product.get("data");
                                if (pd.get("categoryId") != null) {
                                    categoryId = ((Number) pd.get("categoryId")).longValue();
                                }
                            }
                        } catch (Exception ignore) {}
                    }
                }

                Map<String, Object> item = new java.util.HashMap<>();
                item.put("productId", productId);
                item.put("categoryId", categoryId);
                item.put("quantity", d.getQuantity());
                item.put("unitPrice", d.getUnitPrice());
                promoProducts.add(item);
            }

            Map<String, Object> orderCalcReq = new java.util.HashMap<>();
            orderCalcReq.put("products", promoProducts);
            Long customerId = customerInfoService.getCustomerIdFromToken(authHeader);
            orderCalcReq.put("customerId", customerId);

            Map<String, Object> orderCalcResp = promotionServiceClient.calculateOrderPromotions(orderCalcReq, authHeader);
            if (orderCalcResp != null) {
                Object finalAmountObj = orderCalcResp.get("totalFinalAmount");
                Object discountObj = orderCalcResp.get("totalDiscountAmount");
                final BigDecimal finalAmountLocal = finalAmountObj != null ? new BigDecimal(finalAmountObj.toString()) : total;
                final BigDecimal discountLocal = discountObj != null ? new BigDecimal(discountObj.toString()) : total.subtract(finalAmountLocal);
                orderRepository.findById(orderId).ifPresent(o -> { o.setDiscountAmount(discountLocal); o.setTotalAmount(finalAmountLocal); orderRepository.save(o); });
            } else {
                final BigDecimal finalTotalLocal = total;
                orderRepository.findById(orderId).ifPresent(o -> { o.setDiscountAmount(BigDecimal.ZERO); o.setTotalAmount(finalTotalLocal); orderRepository.save(o); });
            }
        } catch (Exception e) {
            System.err.println("Failed to recalculate promotion for order " + orderId + ": " + e.getMessage());
        }
    }

    // Public wrapper to allow other services to trigger promotion recalculation
    public void recalcPromotionsForOrder(Long orderId, String authHeader) {
        recalculateOrderPromotion(orderId, authHeader);
    }

    // Cập nhật trạng thái thanh toán (được gọi từ payment-service)
    public boolean updatePaymentStatus(Long orderId, Order.PaymentStatus paymentStatus) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setPaymentStatus(paymentStatus);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            return true;
        }
        return false;
    }

    // Convert Order to OrderSummary
    private OrderDto.OrderSummary convertToOrderSummary(Order order) {
        OrderDto.OrderSummary summary = new OrderDto.OrderSummary();
        summary.setId(order.getId());
        summary.setCustomerId(order.getCustomerId());
        summary.setTotalAmount(order.getTotalAmount());
        summary.setStatus(order.getStatus());
        summary.setCreatedAt(order.getCreatedAt());
        summary.setCanCancel(canCancelOrder(order.getId()));

        // Đếm số lượng sản phẩm
        Long itemCount = orderDetailRepository.countByOrderId(order.getId());
        summary.setItemCount(itemCount.intValue());

        return summary;
    }

    // Helper methods for service integration
    private Map<String, Object> getProductInfo(Long productUnitId, String authHeader) {
        try {
            // Bước 1: Lấy thông tin product unit để có productId
            System.out.println("DEBUG: Getting product unit info for unitId=" + productUnitId);
            Map<String, Object> unitResponse = productServiceClient.getProductUnitById(1L, productUnitId, authHeader);
            System.out.println("DEBUG: Product Unit response = " + unitResponse);

            if (unitResponse != null && unitResponse.containsKey("data")) {
                Map<String, Object> unitData = (Map<String, Object>) unitResponse.get("data");
                System.out.println("DEBUG: Product Unit data = " + unitData);

                // Lấy productId từ unitData
                Long productId = ((Number) unitData.get("productId")).longValue();
                System.out.println("DEBUG: Found productId = " + productId);

                // Bước 2: Lấy giá hiện tại
                System.out.println("DEBUG: Getting current price for productId=" + productId + ", productUnitId=" + productUnitId);
                Map<String, Object> priceResponse = productServiceClient.getCurrentPrice(productId, productUnitId, authHeader);
                System.out.println("DEBUG: Price response = " + priceResponse);

                if (priceResponse != null && priceResponse.containsKey("data")) {
                    // Tạo response data với thông tin đầy đủ
                    Map<String, Object> result = new HashMap<>();
                    result.put("price", priceResponse.get("data"));
                    result.put("productId", productId);
                    result.put("productUnitId", productUnitId);
                    result.put("unitName", unitData.get("unitName"));
                    result.put("conversionRate", unitData.get("conversionRate"));

                    System.out.println("DEBUG: Final result = " + result);
                    return result;
                }
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Exception calling Product Service: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to get product information: " + e.getMessage());
        }
        throw new RuntimeException("Product unit not found: " + productUnitId);
    }

    private void checkStockAvailability(Long productUnitId, Integer quantity, String authHeader) {
        try {
            Map<String, Object> response = inventoryServiceClient.getStockByProductUnit(productUnitId, authHeader);
            if (response != null && response.containsKey("data")) {
                Map<String, Object> stockData = (Map<String, Object>) response.get("data");
                Integer availableStock = (Integer) stockData.get("quantity");
                if (availableStock == null || availableStock < quantity) {
                    throw new RuntimeException("Insufficient stock for product unit: " + productUnitId);
                }
            } else {
                throw new RuntimeException("Stock information not available for product unit: " + productUnitId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to check stock availability: " + e.getMessage());
        }
    }

    private BigDecimal applyPromotion(BigDecimal totalAmount, Long promotionId,
                                    List<OrderDetailDto.CreateOrderDetailRequest> orderDetails, String authHeader) {
        try {
            Map<String, Object> promotionRequest = Map.of(
                "promotionId", promotionId,
                "totalAmount", totalAmount,
                "orderDetails", orderDetails
            );

            Map<String, Object> response = promotionServiceClient.calculatePromotion(promotionRequest, authHeader);
            if (response != null && response.containsKey("data")) {
                Map<String, Object> promotionData = (Map<String, Object>) response.get("data");
                BigDecimal discountAmount = new BigDecimal(promotionData.get("discountAmount").toString());
                return totalAmount.subtract(discountAmount);
            }
        } catch (Exception e) {
            // Nếu không áp dụng được khuyến mãi, trả về giá gốc
            System.err.println("Failed to apply promotion: " + e.getMessage());
        }
        return totalAmount;
    }

    // Cập nhật trạng thái đơn hàng và xuất kho
    public Optional<OrderDto.OrderResponse> updateOrderStatus(Long id, OrderDto.UpdateStatusRequest request, String authHeader) {
        return orderRepository.findById(id)
                .map(order -> {
                    Order.OrderStatus oldStatus = order.getStatus();
                    order.setStatus(request.getStatus());
                    order.setUpdatedAt(LocalDateTime.now());
                    Order savedOrder = orderRepository.save(order);

                    // Nếu chuyển từ PENDING/CONFIRMED sang DELIVERING, xuất kho
                    if ((oldStatus == Order.OrderStatus.PENDING || oldStatus == Order.OrderStatus.CONFIRMED)
                        && request.getStatus() == Order.OrderStatus.DELIVERING) {
                        processOutboundInventory(savedOrder, authHeader);
                    }

                    return convertToOrderResponse(savedOrder);
                });
    }

    private void processOutboundInventory(Order order, String authHeader) {
        try {
            System.out.println("=== STARTING OUTBOUND INVENTORY PROCESS ===");
            System.out.println("Order ID: " + order.getId());
            System.out.println("Auth Header: " + (authHeader != null ? "Present" : "NULL"));

            List<OrderDetail> orderDetails = orderDetailRepository.findByOrderIdOrderById(order.getId());
            System.out.println("Found " + orderDetails.size() + " order details");

            // Prepare bulk outbound request
            List<Map<String, Object>> bulkRequests = new ArrayList<>();

            for (OrderDetail detail : orderDetails) {
                System.out.println("Preparing order detail: ID=" + detail.getId() +
                    ", ProductUnitId=" + detail.getProductUnitId() +
                    ", Quantity=" + detail.getQuantity());

                // Query inventory-service for stock balances per product unit
                List<Map<String, Object>> stockBalances = inventoryServiceClient.getStockBalanceByProduct(detail.getProductUnitId(), authHeader);

                if (stockBalances == null || stockBalances.isEmpty()) {
                    throw new RuntimeException("No stock balance found for product unit: " + detail.getProductUnitId());
                }

                // Choose a stock location that has availableQuantity >= required quantity
                Map<String, Object> chosen = null;
                for (Map<String, Object> sb : stockBalances) {
                    Integer availableQty = null;
                    Object aq = sb.get("availableQuantity");
                    if (aq != null) {
                        try { availableQty = Integer.valueOf(aq.toString()); } catch (Exception ignored) {}
                    }
                    if (availableQty != null && availableQty >= detail.getQuantity()) {
                        chosen = sb;
                        break;
                    }
                }

                // If none has enough individually, fallback to the first record (let inventory-service validation handle)
                if (chosen == null) {
                    chosen = stockBalances.get(0);
                }

                Long warehouseId = ((Number) chosen.get("warehouseId")).longValue();
                Long stockLocationId = ((Number) chosen.get("stockLocationId")).longValue();

                Map<String, Object> inventoryRequest = Map.of(
                    "productUnitId", detail.getProductUnitId(),
                    "quantity", detail.getQuantity(),
                    "transactionDate", LocalDateTime.now().toString(),
                    "note", "Xuất kho cho đơn hàng #" + order.getId(),
                    "referenceNumber", "ORDER-" + order.getId(),
                    "stockLocationId", stockLocationId,
                    "warehouseId", warehouseId
                );

                bulkRequests.add(inventoryRequest);
            }

            System.out.println("Sending bulk inventory request with " + bulkRequests.size() + " items");

            // Use bulk outbound API
            Map<String, Object> response = inventoryServiceClient.createBulkOutboundInventory(bulkRequests, authHeader);
            System.out.println("Bulk inventory service response: " + response);

            System.out.println("=== OUTBOUND INVENTORY PROCESS COMPLETED ===");
        } catch (Exception e) {
            System.err.println("=== OUTBOUND INVENTORY PROCESS FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END ERROR DETAILS ===");
        }
    }
}
