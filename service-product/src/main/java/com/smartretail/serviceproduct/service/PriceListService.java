package com.smartretail.serviceproduct.service;

import com.smartretail.serviceproduct.dto.PriceListDto;
import com.smartretail.serviceproduct.model.PriceList;
import com.smartretail.serviceproduct.model.ProductUnit;
import com.smartretail.serviceproduct.repository.PriceListRepository;
import com.smartretail.serviceproduct.repository.ProductUnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PriceListService {

    @Autowired
    private PriceListRepository priceListRepository;

    @Autowired
    private ProductUnitRepository productUnitRepository;

    // Create new price
    public PriceListDto createPrice(PriceListDto priceDto) {
        ProductUnit productUnit = productUnitRepository.findById(priceDto.getProductUnitId())
                .orElseThrow(() -> new RuntimeException("ProductUnit not found with id: " + priceDto.getProductUnitId()));

        // Kiểm tra xem có giá nào đang hiệu lực trong khoảng thời gian này không (bỏ qua giá cơ bản)
        if (hasOverlappingPrice(priceDto.getProductUnitId(), priceDto.getTimeStart(), priceDto.getTimeEnd())) {
            throw new RuntimeException("Đã có giá hiệu lực trong khoảng thời gian này. Vui lòng chọn thời gian khác hoặc cập nhật giá hiện tại.");
        }

        // Tự động cập nhật thời gian hiệu lực của giá cơ bản nếu cần
        updateBasicPriceTimeRange(priceDto.getProductUnitId(), priceDto.getTimeStart(), priceDto.getTimeEnd());

        PriceList priceList = new PriceList();
        priceList.setProductUnit(productUnit);
        priceList.setPrice(priceDto.getPrice());
        priceList.setTimeStart(priceDto.getTimeStart());
        priceList.setTimeEnd(priceDto.getTimeEnd());
        priceList.setActive(true);

        PriceList savedPrice = priceListRepository.save(priceList);
        return convertToDto(savedPrice);
    }

        // Kiểm tra xem có giá nào đang hiệu lực trong khoảng thời gian này không
    // Bỏ qua giá cơ bản (giá có thời gian hiệu lực dài - 10 năm)
    private boolean hasOverlappingPrice(Long productUnitId, LocalDateTime timeStart, LocalDateTime timeEnd) {
        List<PriceList> existingPrices = priceListRepository.findByProductUnitIdAndActiveTrue(productUnitId);

        for (PriceList existingPrice : existingPrices) {
            // Bỏ qua giá cơ bản (giá có thời gian hiệu lực dài - 10 năm)
            if (isBasicPrice(existingPrice)) {
                continue;
            }

            // Kiểm tra xem có overlap không
            if (timeStart.isBefore(existingPrice.getTimeEnd()) && timeEnd.isAfter(existingPrice.getTimeStart())) {
                return true;
            }
        }
        return false;
    }

    // Kiểm tra xem có phải giá cơ bản không (thời gian hiệu lực dài - 10 năm)
    private boolean isBasicPrice(PriceList price) {
        if (price.getTimeEnd() == null) {
            return false;
        }

        // Nếu thời gian hiệu lực >= 10 năm thì coi là giá cơ bản
        long daysBetween = java.time.Duration.between(price.getTimeStart(), price.getTimeEnd()).toDays();
        return daysBetween >= 3650; // 10 năm = 3650 ngày
    }

    // Tự động cập nhật thời gian hiệu lực của giá cơ bản
    private void updateBasicPriceTimeRange(Long productUnitId, LocalDateTime newPriceStart, LocalDateTime newPriceEnd) {
        List<PriceList> existingPrices = priceListRepository.findByProductUnitIdAndActiveTrue(productUnitId);

        for (PriceList existingPrice : existingPrices) {
            if (isBasicPrice(existingPrice)) {
                // Nếu giá cơ bản có overlap với giá mới, cập nhật thời gian hiệu lực
                if (hasTimeOverlap(existingPrice.getTimeStart(), existingPrice.getTimeEnd(), newPriceStart, newPriceEnd)) {
                    // Cập nhật thời gian kết thúc của giá cơ bản thành thời gian bắt đầu của giá mới
                    existingPrice.setTimeEnd(newPriceStart.minusSeconds(1));
                    priceListRepository.save(existingPrice);

                    System.out.println("✅ Đã cập nhật thời gian hiệu lực của giá cơ bản: " +
                                    existingPrice.getTimeStart() + " đến " + existingPrice.getTimeEnd());
                }
            }
        }
    }

    // Kiểm tra xem có overlap thời gian không
    private boolean hasTimeOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        if (end1 == null || end2 == null) {
            return false;
        }
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    // Get price history by product
    public List<PriceListDto> getPriceHistoryByProduct(Long productId) {
        List<PriceList> prices = priceListRepository.findPriceHistoryByProduct(productId);
        return prices.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Get current price by product unit
    public Optional<BigDecimal> getCurrentPrice(Long productUnitId) {
        return priceListRepository.findCurrentPrice(productUnitId, LocalDateTime.now());
    }

    // Update price
    public Optional<PriceListDto> updatePrice(Long id, PriceListDto priceDto) {
        Optional<PriceList> existingPrice = priceListRepository.findById(id);
        if (existingPrice.isPresent()) {
            PriceList price = existingPrice.get();

            price.setPrice(priceDto.getPrice());
            price.setTimeStart(priceDto.getTimeStart());
            price.setTimeEnd(priceDto.getTimeEnd());

            PriceList updatedPrice = priceListRepository.save(price);
            return Optional.of(convertToDto(updatedPrice));
        }
        return Optional.empty();
    }

    // Delete price
    public boolean deletePrice(Long id) {
        Optional<PriceList> price = priceListRepository.findById(id);
        if (price.isPresent()) {
            PriceList p = price.get();
            p.setActive(false);
            priceListRepository.save(p);
            return true;
        }
        return false;
    }

    // Get prices by product unit
    public List<PriceListDto> getPricesByProductUnit(Long productUnitId) {
        List<PriceList> prices = priceListRepository.findByProductUnitIdAndActiveTrue(productUnitId);
        return prices.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Convert entity to DTO
    private PriceListDto convertToDto(PriceList priceList) {
        return new PriceListDto(
            priceList.getId(),
            priceList.getProductUnit().getId(),
            priceList.getProductUnit().getProduct().getId(),
            priceList.getProductUnit().getProduct().getName(),
            priceList.getProductUnit().getUnit().getId(),
            priceList.getProductUnit().getUnit().getName(),
            priceList.getPrice(),
            priceList.getTimeStart(),
            priceList.getTimeEnd(),
            priceList.getActive(),
            priceList.getCreatedAt()
        );
    }
}
