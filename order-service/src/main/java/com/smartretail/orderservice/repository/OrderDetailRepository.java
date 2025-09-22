package com.smartretail.orderservice.repository;

import com.smartretail.orderservice.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    // Tìm order details theo order ID
    List<OrderDetail> findByOrderIdOrderById(Long orderId);

    // Tìm order detail theo order ID và product unit ID
    @Query("SELECT od FROM OrderDetail od WHERE od.orderId = :orderId AND od.productUnitId = :productUnitId")
    Optional<OrderDetail> findByOrderIdAndProductUnitId(@Param("orderId") Long orderId,
                                                        @Param("productUnitId") Long productUnitId);

    // Xóa tất cả order details của một order
    void deleteByOrderId(Long orderId);

    // Đếm số lượng sản phẩm trong đơn hàng
    @Query("SELECT COUNT(od) FROM OrderDetail od WHERE od.orderId = :orderId")
    Long countByOrderId(@Param("orderId") Long orderId);

    // Tính tổng số lượng sản phẩm trong đơn hàng
    @Query("SELECT SUM(od.quantity) FROM OrderDetail od WHERE od.orderId = :orderId")
    Integer sumQuantityByOrderId(@Param("orderId") Long orderId);

    // Tìm order details theo product unit ID
    List<OrderDetail> findByProductUnitIdOrderByOrderIdDesc(Long productUnitId);

    // Tìm order details có giá trị cao nhất
    @Query("SELECT od FROM OrderDetail od ORDER BY od.subtotal DESC")
    List<OrderDetail> findTopByOrderBySubtotalDesc();
}
