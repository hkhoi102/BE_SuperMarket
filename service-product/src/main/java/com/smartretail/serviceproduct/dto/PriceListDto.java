package com.smartretail.serviceproduct.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceListDto {

    private Long id;
    private Long productUnitId;
    private Long productId;
    private String productName;
    private Long unitId;
    private String unitName;
    private BigDecimal price;
    private LocalDateTime timeStart;
    private LocalDateTime timeEnd;
    private Boolean active;
    private LocalDateTime createdAt;

    // Constructors
    public PriceListDto() {}

    public PriceListDto(Long id, Long productUnitId, Long productId, String productName,
                       Long unitId, String unitName, BigDecimal price, LocalDateTime timeStart,
                       LocalDateTime timeEnd, Boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.productUnitId = productUnitId;
        this.productId = productId;
        this.productName = productName;
        this.unitId = unitId;
        this.unitName = unitName;
        this.price = price;
        this.timeStart = timeStart;
        this.timeEnd = timeEnd;
        this.active = active;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductUnitId() {
        return productUnitId;
    }

    public void setProductUnitId(Long productUnitId) {
        this.productUnitId = productUnitId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Long getUnitId() {
        return unitId;
    }

    public void setUnitId(Long unitId) {
        this.unitId = unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getTimeStart() {
        return timeStart;
    }

    public void setTimeStart(LocalDateTime timeStart) {
        this.timeStart = timeStart;
    }

    public LocalDateTime getTimeEnd() {
        return timeEnd;
    }

    public void setTimeEnd(LocalDateTime timeEnd) {
        this.timeEnd = timeEnd;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
