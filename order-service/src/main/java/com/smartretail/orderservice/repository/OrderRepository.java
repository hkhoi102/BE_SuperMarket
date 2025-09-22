package com.smartretail.orderservice.repository;

import com.smartretail.orderservice.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Tìm đơn hàng theo customer ID
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Tìm đơn hàng theo customer ID với phân trang
    Page<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    // Tìm đơn hàng theo trạng thái
    List<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status);

    // Tìm đơn hàng theo trạng thái với phân trang
    Page<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);

    // Tìm đơn hàng theo customer ID và trạng thái
    List<Order> findByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, Order.OrderStatus status);

    // Tìm đơn hàng theo khoảng thời gian
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    // Tìm đơn hàng theo khoảng thời gian với phân trang
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    Page<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate,
                                     Pageable pageable);

    // Tìm đơn hàng có thể hủy (PENDING hoặc CONFIRMED)
    @Query("SELECT o FROM Order o WHERE o.id = :orderId AND o.status IN ('PENDING', 'CONFIRMED')")
    Optional<Order> findCancellableOrder(@Param("orderId") Long orderId);

    // Thống kê đơn hàng theo trạng thái
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();

    // Tìm đơn hàng có promotion được áp dụng
    List<Order> findByPromotionAppliedIdIsNotNull();

    // Tìm đơn hàng theo tổng tiền
    @Query("SELECT o FROM Order o WHERE o.totalAmount >= :minAmount AND o.totalAmount <= :maxAmount ORDER BY o.createdAt DESC")
    List<Order> findByTotalAmountBetween(@Param("minAmount") java.math.BigDecimal minAmount,
                                       @Param("maxAmount") java.math.BigDecimal maxAmount);
}
