package com.smartretail.serviceproduct.repository;

import com.smartretail.serviceproduct.model.PriceList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceListRepository extends JpaRepository<PriceList, Long> {

    List<PriceList> findByProductUnitIdAndActiveTrue(Long productUnitId);

    @Query("SELECT p FROM PriceList p WHERE p.productUnit.id = :productUnitId AND p.active = true " +
           "AND (:time IS NULL OR (p.timeStart <= :time AND (p.timeEnd IS NULL OR p.timeEnd > :time))) " +
           "ORDER BY p.timeStart DESC")
    List<PriceList> findCurrentPricesByProductUnit(
        @Param("productUnitId") Long productUnitId,
        @Param("time") LocalDateTime time
    );

    @Query("SELECT p FROM PriceList p WHERE p.productUnit.product.id = :productId AND p.active = true " +
           "ORDER BY p.timeStart DESC")
    List<PriceList> findPriceHistoryByProduct(@Param("productId") Long productId);

    Optional<PriceList> findTopByProductUnitIdAndActiveTrueOrderByTimeStartDesc(Long productUnitId);

    @Query("SELECT p.price FROM PriceList p WHERE p.productUnit.id = :productUnitId AND p.active = true " +
           "AND p.timeStart <= :currentTime AND (p.timeEnd IS NULL OR p.timeEnd > :currentTime)")
    Optional<BigDecimal> findCurrentPrice(@Param("productUnitId") Long productUnitId,
                                        @Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT p FROM PriceList p WHERE p.productUnit.id = :productUnitId AND p.active = true " +
           "AND p.timeStart <= CURRENT_TIMESTAMP AND (p.timeEnd IS NULL OR p.timeEnd > CURRENT_TIMESTAMP) " +
           "ORDER BY p.timeStart DESC")
    PriceList findCurrentPriceByProductUnitId(@Param("productUnitId") Long productUnitId);
}
