package com.smartretail.inventoryservice.service;

import com.smartretail.inventoryservice.dto.InventoryDto;
import com.smartretail.inventoryservice.client.ProductServiceClient;
import com.smartretail.inventoryservice.dto.StockAdjustmentDto;
import com.smartretail.inventoryservice.dto.TransferRequestDto;
import com.smartretail.inventoryservice.model.Inventory;
import com.smartretail.inventoryservice.model.StockBalance;
import com.smartretail.inventoryservice.model.StockLocation;
import com.smartretail.inventoryservice.model.Warehouse;
import com.smartretail.inventoryservice.repository.InventoryRepository;
import com.smartretail.inventoryservice.repository.StockBalanceRepository;
import com.smartretail.inventoryservice.repository.WarehouseRepository;
import com.smartretail.inventoryservice.repository.StockLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockLocationRepository stockLocationRepository;
    private final ProductServiceClient productServiceClient;

    // Tạo giao dịch kho
    public InventoryDto createInventoryTransaction(InventoryDto inventoryDto) {
        log.info("Creating inventory transaction: {}", inventoryDto);

                // Get warehouse and stock location entities
        Warehouse warehouse = warehouseRepository.findById(inventoryDto.getWarehouseId())
                .orElseThrow(() -> new RuntimeException("Warehouse not found with id: " + inventoryDto.getWarehouseId()));
        StockLocation stockLocation = stockLocationRepository.findById(inventoryDto.getStockLocationId())
                .orElseThrow(() -> new RuntimeException("Stock location not found with id: " + inventoryDto.getStockLocationId()));

        // Create inventory record
        Inventory inventory = new Inventory();
        inventory.setTransactionType(inventoryDto.getTransactionType());
        // Chuẩn hóa số lượng về đơn vị cơ bản (default) của sản phẩm
        int normalizedQty = normalizeToBaseQuantity(inventoryDto.getProductUnitId(), inventoryDto.getQuantity());
        inventory.setQuantity(normalizedQty);
        inventory.setTransactionDate(inventoryDto.getTransactionDate());
        inventory.setNote(inventoryDto.getNote());
        inventory.setReferenceNumber(inventoryDto.getReferenceNumber());
        inventory.setProductUnitId(inventoryDto.getProductUnitId());
        inventory.setStockLocation(stockLocation);
        inventory.setWarehouse(warehouse);

        Inventory savedInventory = inventoryRepository.save(inventory);

        // Update stock balance
        updateStockBalance(savedInventory);

        return convertToDto(savedInventory);
    }

    // Lấy danh sách giao dịch kho
    public List<InventoryDto> getInventoryTransactions(
            String transactionType,
            Long warehouseId,
            Long stockLocationId) {

        List<Inventory> inventories;

        if (transactionType != null) {
            inventories = inventoryRepository.findByTransactionType(
                Inventory.TransactionType.valueOf(transactionType.toUpperCase()));
        } else if (warehouseId != null) {
            inventories = inventoryRepository.findByWarehouse_Id(warehouseId);
        } else if (stockLocationId != null) {
            inventories = inventoryRepository.findByStockLocation_Id(stockLocationId);
        } else {
            inventories = inventoryRepository.findAll();
        }

        return inventories.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Lấy chi tiết giao dịch kho
    public Optional<InventoryDto> getInventoryTransactionById(Long id) {
        return inventoryRepository.findById(id)
                .map(this::convertToDto);
    }

    // Cập nhật giao dịch kho
    public InventoryDto updateInventoryTransaction(Long id, InventoryDto inventoryDto) {
        Inventory existingInventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory transaction not found with id: " + id));

                // Get warehouse and stock location entities
        Warehouse warehouse = warehouseRepository.findById(inventoryDto.getWarehouseId())
                .orElseThrow(() -> new RuntimeException("Warehouse not found with id: " + inventoryDto.getWarehouseId()));
        StockLocation stockLocation = stockLocationRepository.findById(inventoryDto.getStockLocationId())
                .orElseThrow(() -> new RuntimeException("Stock location not found with id: " + inventoryDto.getStockLocationId()));

        // Update fields
        existingInventory.setTransactionType(inventoryDto.getTransactionType());
        int normalizedQty = normalizeToBaseQuantity(inventoryDto.getProductUnitId(), inventoryDto.getQuantity());
        existingInventory.setQuantity(normalizedQty);
        existingInventory.setTransactionDate(inventoryDto.getTransactionDate());
        existingInventory.setNote(inventoryDto.getNote());
        existingInventory.setReferenceNumber(inventoryDto.getReferenceNumber());
        existingInventory.setProductUnitId(inventoryDto.getProductUnitId());
        existingInventory.setStockLocation(stockLocation);
        existingInventory.setWarehouse(warehouse);

        Inventory updatedInventory = inventoryRepository.save(existingInventory);

        // Update stock balance
        updateStockBalance(updatedInventory);

        return convertToDto(updatedInventory);
    }

    // Xóa giao dịch kho
    public void deleteInventoryTransaction(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory transaction not found with id: " + id));

        // Reverse stock balance impact
        reverseStockBalanceImpact(inventory);

        inventoryRepository.delete(inventory);
    }

    // Xử lý nhập kho
    public InventoryDto processInboundInventory(InventoryDto inboundDto) {
        inboundDto.setTransactionType(Inventory.TransactionType.IMPORT);
        return createInventoryTransaction(inboundDto);
    }

    // Xử lý nhập kho nhiều sản phẩm cùng lúc (bulk inbound)
    @Transactional
    public List<InventoryDto> processBulkInboundInventory(List<InventoryDto> inboundDtos) {
        List<InventoryDto> createdTransactions = new ArrayList<>();

        for (InventoryDto inboundDto : inboundDtos) {
            inboundDto.setTransactionType(Inventory.TransactionType.IMPORT);
            InventoryDto created = createInventoryTransaction(inboundDto);
            createdTransactions.add(created);
        }

        return createdTransactions;
    }

    // Xử lý xuất kho
    public InventoryDto processOutboundInventory(InventoryDto outboundDto) {
        // Check stock availability
        checkStockAvailability(outboundDto.getProductUnitId(),
                             outboundDto.getStockLocationId(),
                             outboundDto.getQuantity());

        outboundDto.setTransactionType(Inventory.TransactionType.EXPORT);
        return createInventoryTransaction(outboundDto);
    }

    // Xử lý xuất kho nhiều sản phẩm cùng lúc (bulk outbound)
    @Transactional
    public List<InventoryDto> processBulkOutboundInventory(List<InventoryDto> outboundDtos) {
        List<InventoryDto> createdTransactions = new ArrayList<>();

        // Validate all items first
        for (InventoryDto outboundDto : outboundDtos) {
            // Check stock availability for each item
            checkStockAvailability(outboundDto.getProductUnitId(),
                                 outboundDto.getStockLocationId(),
                                 outboundDto.getQuantity());
        }

        // Process all items if validation passes
        for (InventoryDto outboundDto : outboundDtos) {
            outboundDto.setTransactionType(Inventory.TransactionType.EXPORT);
            InventoryDto createdTransaction = createInventoryTransaction(outboundDto);
            createdTransactions.add(createdTransaction);
        }

        return createdTransactions;
    }

    // Xử lý chuyển kho: EXPORT từ kho nguồn, IMPORT vào kho đích
    public List<InventoryDto> processStockTransfer(TransferRequestDto request) {
        // 1) EXPORT từ kho nguồn
        InventoryDto exportTx = new InventoryDto();
        exportTx.setTransactionType(Inventory.TransactionType.EXPORT);
        exportTx.setQuantity(request.getQuantity());
        exportTx.setTransactionDate(request.getTransactionDate());
        exportTx.setNote("Xuất chuyển kho: " + request.getNote());
        exportTx.setReferenceNumber(request.getReferenceNumber());
        exportTx.setProductUnitId(request.getProductUnitId());
        exportTx.setStockLocationId(request.getSourceStockLocationId());
        exportTx.setWarehouseId(request.getSourceWarehouseId());

        InventoryDto createdExport = processOutboundInventory(exportTx);

        // 2) IMPORT vào kho đích
        InventoryDto importTx = new InventoryDto();
        importTx.setTransactionType(Inventory.TransactionType.IMPORT);
        importTx.setQuantity(request.getQuantity());
        importTx.setTransactionDate(request.getTransactionDate());
        importTx.setNote("Nhập chuyển kho: " + request.getNote());
        importTx.setReferenceNumber(request.getReferenceNumber());
        importTx.setProductUnitId(request.getProductUnitId());
        importTx.setStockLocationId(request.getDestinationStockLocationId());
        importTx.setWarehouseId(request.getDestinationWarehouseId());

        InventoryDto createdImport = processInboundInventory(importTx);

        return java.util.Arrays.asList(createdExport, createdImport);
    }

    // Xử lý điều chỉnh kho
    public InventoryDto processStockAdjustment(StockAdjustmentDto adjustmentDto) {
        InventoryDto inventoryDto = new InventoryDto();
        inventoryDto.setTransactionType(Inventory.TransactionType.ADJUST);
        // For ADJUST, quantity must be the new counted quantity
        inventoryDto.setQuantity(adjustmentDto.getNewQuantity());
        inventoryDto.setTransactionDate(adjustmentDto.getAdjustmentDate() != null
                ? adjustmentDto.getAdjustmentDate() : java.time.LocalDateTime.now());
        inventoryDto.setNote(adjustmentDto.getReason() + ": " + adjustmentDto.getNote());
        inventoryDto.setReferenceNumber(adjustmentDto.getReferenceNumber());
        inventoryDto.setProductUnitId(adjustmentDto.getProductUnitId());
        inventoryDto.setStockLocationId(adjustmentDto.getStockLocationId());
        inventoryDto.setWarehouseId(adjustmentDto.getWarehouseId());

        return createInventoryTransaction(inventoryDto);
    }

    // Cập nhật tồn kho
    private void updateStockBalance(Inventory inventory) {
        Long baseProductUnitId = resolveBaseProductUnitId(inventory.getProductUnitId());
        Optional<StockBalance> stockBalanceOpt = stockBalanceRepository
                .findByProductUnitIdAndStockLocationAndWarehouse(
                        baseProductUnitId,
                        inventory.getStockLocation(),
                        inventory.getWarehouse());

        StockBalance stockBalance;

        switch (inventory.getTransactionType()) {
            case IMPORT:
                stockBalance = stockBalanceOpt.orElseGet(() -> createNewStockBalance(inventory, baseProductUnitId));
                stockBalance.setQuantity(stockBalance.getQuantity() + inventory.getQuantity());
                break;
            case EXPORT:
                stockBalance = stockBalanceOpt.orElseThrow(() ->
                        new RuntimeException("No stock balance found for export at this warehouse/location"));
                stockBalance.setQuantity(stockBalance.getQuantity() - inventory.getQuantity());
                break;
            case ADJUST:
                stockBalance = stockBalanceOpt.orElseGet(() -> createNewStockBalance(inventory, baseProductUnitId));
                stockBalance.setQuantity(inventory.getQuantity());
                break;
            case TRANSFER:
                stockBalance = stockBalanceOpt.orElseGet(() -> createNewStockBalance(inventory, baseProductUnitId));
                // Implement real transfer logic if you have source/destination
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + inventory.getTransactionType());
        }

        // Recalculate available quantity after any change
        stockBalance.setAvailableQuantity(stockBalance.getQuantity() - stockBalance.getReservedQuantity());
        stockBalance.setLastUpdatedAt(LocalDateTime.now());
        stockBalanceRepository.save(stockBalance);
    }

    // Tạo tồn kho mới
    private StockBalance createNewStockBalance(Inventory inventory, Long baseProductUnitId) {
        StockBalance stockBalance = new StockBalance();
        stockBalance.setProductUnitId(baseProductUnitId);
        stockBalance.setStockLocation(inventory.getStockLocation());
        stockBalance.setWarehouse(inventory.getWarehouse());
        stockBalance.setQuantity(0);
        stockBalance.setReservedQuantity(0);
        stockBalance.setAvailableQuantity(0);
        return stockBalance;
    }

    // Kiểm tra tồn kho
    private void checkStockAvailability(Long productUnitId, Long stockLocationId, Integer quantity) {
        StockLocation stockLocation = stockLocationRepository.findById(stockLocationId)
                .orElseThrow(() -> new RuntimeException("Stock location not found with id: " + stockLocationId));
        Warehouse warehouse = stockLocation.getWarehouse();
        Optional<StockBalance> stockBalance = stockBalanceRepository
                .findByProductUnitIdAndStockLocationAndWarehouse(productUnitId, stockLocation, warehouse);

        int normalizedQty = normalizeToBaseQuantity(productUnitId, quantity);
        if (stockBalance.isPresent() && stockBalance.get().getAvailableQuantity() < normalizedQty) {
            throw new RuntimeException("Insufficient stock. Available: " +
                stockBalance.get().getAvailableQuantity() + ", Requested (base): " + normalizedQty);
        }
    }

    // Đảo ngược tác động tồn kho
    private void reverseStockBalanceImpact(Inventory inventory) {
        Long baseProductUnitId = resolveBaseProductUnitId(inventory.getProductUnitId());
        StockBalance stockBalance = stockBalanceRepository
                .findByProductUnitIdAndStockLocationAndWarehouse(
                    baseProductUnitId,
                    inventory.getStockLocation(),
                    inventory.getWarehouse())
                .orElse(null);

        if (stockBalance != null) {
            switch (inventory.getTransactionType()) {
                case IMPORT:
                    stockBalance.setQuantity(stockBalance.getQuantity() - inventory.getQuantity());
                    break;
                case EXPORT:
                    stockBalance.setQuantity(stockBalance.getQuantity() + inventory.getQuantity());
                    break;
                case ADJUST:
                    // Reset to previous value or handle as needed
                    break;
                case TRANSFER:
                    // No-op for reverse as real transfer should have two transactions
                    break;
            }
            stockBalanceRepository.save(stockBalance);
        }
    }



    // Convert entity to DTO
    private InventoryDto convertToDto(Inventory inventory) {
        InventoryDto dto = new InventoryDto();
        dto.setId(inventory.getId());
        dto.setTransactionType(inventory.getTransactionType());
        dto.setQuantity(inventory.getQuantity());
        dto.setTransactionDate(inventory.getTransactionDate());
        dto.setNote(inventory.getNote());
        dto.setReferenceNumber(inventory.getReferenceNumber());
        dto.setProductUnitId(inventory.getProductUnitId());
        dto.setStockLocationId(inventory.getStockLocation().getId());
        dto.setWarehouseId(inventory.getWarehouse().getId());
        dto.setCreatedAt(inventory.getCreatedAt());
        dto.setUpdatedAt(inventory.getUpdatedAt());
        return dto;
    }

    // ===== Helper: Quy đổi về đơn vị cơ bản của sản phẩm =====
    private int normalizeToBaseQuantity(Long productUnitId, Integer quantity) {
        if (quantity == null) return 0;
        try {
            ProductServiceClient.ProductUnitResponse unit = productServiceClient.getProductUnitById(productUnitId);
            if (unit == null) return quantity;

            double conv = unit.getConversionRate() != null ? unit.getConversionRate() : 1.0d;
            // Nếu đơn vị hiện tại là default (conv=1) thì giữ nguyên; nếu là lốc/thùng thì nhân lên
            double result = quantity * conv;
            return (int)Math.round(result);
        } catch (Exception ex) {
            // Fallback: nếu không gọi được product-service thì không quy đổi
            return quantity;
        }
    }

    private Long resolveBaseProductUnitId(Long productUnitId) {
        try {
            ProductServiceClient.ProductUnitResponse unit = productServiceClient.getProductUnitById(productUnitId);
            if (unit == null) return productUnitId;
            if (Boolean.TRUE.equals(unit.getIsDefault())) return productUnitId;

            // Lấy đơn vị default của cùng product
            java.util.List<ProductServiceClient.ProductUnitResponse> list =
                    productServiceClient.getProductUnitsByProductId(unit.getProductId());
            if (list != null) {
                for (ProductServiceClient.ProductUnitResponse u : list) {
                    if (Boolean.TRUE.equals(u.getIsDefault())) {
                        return u.getId();
                    }
                }
            }
            return productUnitId;
        } catch (Exception ex) {
            return productUnitId;
        }
    }
}
