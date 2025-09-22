package com.smartretail.serviceproduct.service;

import com.smartretail.serviceproduct.dto.ProductDto;
import com.smartretail.serviceproduct.dto.ProductUnitInfo;
import com.smartretail.serviceproduct.model.Product;
import com.smartretail.serviceproduct.model.ProductCategory;
import com.smartretail.serviceproduct.model.BarcodeMapping;
import com.smartretail.serviceproduct.model.ProductUnit;
import com.smartretail.serviceproduct.model.PriceList;
import com.smartretail.serviceproduct.model.Unit;
import com.smartretail.serviceproduct.repository.ProductRepository;
import com.smartretail.serviceproduct.repository.ProductCategoryRepository;
import com.smartretail.serviceproduct.repository.ProductUnitRepository;
import com.smartretail.serviceproduct.repository.PriceListRepository;
import com.smartretail.serviceproduct.repository.UnitRepository;
import com.smartretail.serviceproduct.repository.BarcodeMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository categoryRepository;

    @Autowired
    private ProductUnitRepository productUnitRepository;

    @Autowired
    private PriceListRepository priceListRepository;

    @Autowired
    private UnitRepository unitRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BarcodeMappingRepository barcodeMappingRepository;

    @Value("${inventory.service.name:inventory-service}")
    private String inventoryServiceName;

    // Create new product
    public ProductDto createProduct(ProductDto productDto) {
        ProductCategory category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + productDto.getCategoryId()));

        if (productRepository.existsByNameAndCategoryId(productDto.getName(), productDto.getCategoryId())) {
            throw new RuntimeException("Product with name '" + productDto.getName() + "' already exists in this category");
        }

        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setImageUrl(productDto.getImageUrl());
        product.setExpirationDate(productDto.getExpirationDate());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        // Tự động tạo đơn vị cơ bản cho sản phẩm (không tạo giá ban đầu)
        ProductUnit defaultProductUnit = createDefaultProductUnit(savedProduct, productDto.getDefaultUnitId());

        // Nếu có gửi kèm barcodes khi tạo sản phẩm, gán vào ProductUnit mặc định
        if (productDto.getBarcodes() != null && !productDto.getBarcodes().isEmpty()) {
            for (ProductDto.BarcodeInput barcodeInput : productDto.getBarcodes()) {
                BarcodeMapping barcodeMapping = new BarcodeMapping();
                barcodeMapping.setProductUnit(defaultProductUnit);
                barcodeMapping.setCode(barcodeInput.code);
                barcodeMapping.setType(barcodeInput.type);
                barcodeMappingRepository.save(barcodeMapping);
            }
            System.out.println("✅ Đã tạo " + productDto.getBarcodes().size() + " barcode mapping cho sản phẩm: " + product.getName());
        }

        return convertToDto(savedProduct);
    }

        // Tự động tạo đơn vị cơ bản cho sản phẩm mới (không tạo giá ban đầu)
    private ProductUnit createDefaultProductUnit(Product product, Long defaultUnitId) {
        try {
            // Lấy đơn vị được chọn hoặc đơn vị mặc định
            Unit selectedUnit;
            if (defaultUnitId != null) {
                selectedUnit = unitRepository.findById(defaultUnitId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn vị với ID: " + defaultUnitId));

                // Kiểm tra đơn vị có active không
                if (!selectedUnit.getActive()) {
                    throw new RuntimeException("Đơn vị với ID " + defaultUnitId + " không hoạt động");
                }
            } else {
                // Nếu không chọn đơn vị, dùng đơn vị mặc định (Lon)
                selectedUnit = unitRepository.findByActiveTrue()
                        .stream()
                        .filter(unit -> unit.getIsDefault() != null && unit.getIsDefault())
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn vị mặc định"));
            }

            // Tự động tính conversionRate dựa trên đơn vị
            int conversionRate = calculateConversionRate(selectedUnit);

            // Tạo ProductUnit với đơn vị được chọn
            ProductUnit productUnit = new ProductUnit(product, selectedUnit, conversionRate, true);
            ProductUnit savedProductUnit = productUnitRepository.save(productUnit);

            // Không tạo giá ban đầu - giá sẽ được set riêng qua PriceController
            System.out.println("✅ Đã tạo đơn vị " + selectedUnit.getName() + " cho sản phẩm " + product.getName() +
                             " (chưa có giá - cần set giá riêng)");

            return savedProductUnit;
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tạo đơn vị và giá cơ bản: " + e.getMessage());
            throw new RuntimeException("Không thể tạo đơn vị và giá cơ bản: " + e.getMessage());
        }
    }

        // Tự động tính conversionRate dựa trên đơn vị
    private int calculateConversionRate(Unit unit) {
        String unitName = unit.getName().toLowerCase();
        String description = unit.getDescription() != null ? unit.getDescription().toLowerCase() : "";

        // Dựa vào tên và mô tả đơn vị để tính conversionRate
        if (unitName.contains("thùng") || description.contains("24 lon")) {
            return 24; // 1 thùng = 24 lon (số lượng)
        } else if (unitName.contains("chai") || description.contains("500ml")) {
            return 1; // 1 chai = 1 chai (không đổi)
        } else if (unitName.contains("gói") || unitName.contains("hộp")) {
            return 1; // 1 gói/hộp = 1 gói/hộp
        } else {
            return 1; // Mặc định
        }
    }

    // Get all products with pagination and filters
    public Page<ProductDto> getAllProducts(String name, Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findActiveProductsWithFilters(name, categoryId, pageable);
        return products.map(this::convertToDto);
    }

    // Get product by ID
    public Optional<ProductDto> getProductById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(this::convertToDto);
    }

    // Get product by barcode/QR code (mapped to ProductUnit)
    public ProductDto getProductByCode(String code) {
        String normalized = code == null ? null : code.trim();
        if (normalized == null || normalized.isEmpty()) {
            throw new IllegalArgumentException("Code is required");
        }
        BarcodeMapping mapping = barcodeMappingRepository.findByCode(normalized)
                .orElseThrow(() -> new RuntimeException("Code not found: " + normalized));

        ProductUnit pu = mapping.getProductUnit();
        Product product = pu.getProduct();
        ProductDto dto = convertToDto(product);
        // Ưu tiên đơn vị trùng với mã quét: đưa lên đầu danh sách
        java.util.List<ProductUnitInfo> infos = dto.getProductUnits();
        if (infos != null) {
            infos.sort((a, b) -> a.getId().equals(pu.getId()) ? -1 : (b.getId().equals(pu.getId()) ? 1 : 0));
        }
        return dto;
    }

    // ===== Barcode admin APIs =====
    public BarcodeMapping addBarcode(Long productUnitId, String code, String type) {
        if (code == null || code.trim().isEmpty()) {
            throw new RuntimeException("Code is required");
        }
        String normalized = code.trim();
        if (barcodeMappingRepository.findByCode(normalized).isPresent()) {
            throw new RuntimeException("Barcode already exists: " + normalized);
        }
        ProductUnit pu = productUnitRepository.findById(productUnitId)
                .orElseThrow(() -> new RuntimeException("ProductUnit not found: " + productUnitId));
        BarcodeMapping bm = new BarcodeMapping();
        bm.setProductUnit(pu);
        bm.setCode(normalized);
        bm.setType(type);
        return barcodeMappingRepository.save(bm);
    }

    public void deleteBarcode(Long id) {
        if (!barcodeMappingRepository.existsById(id)) {
            throw new RuntimeException("Barcode not found: " + id);
        }
        barcodeMappingRepository.deleteById(id);
    }

    // Update product
    public Optional<ProductDto> updateProduct(Long id, ProductDto productDto) {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();

            // Check if category is being changed
            if (!product.getCategory().getId().equals(productDto.getCategoryId())) {
                ProductCategory newCategory = categoryRepository.findById(productDto.getCategoryId())
                        .orElseThrow(() -> new RuntimeException("Category not found with id: " + productDto.getCategoryId()));
                product.setCategory(newCategory);
            }

            // Check if name conflicts in the same category
            if (!product.getName().equals(productDto.getName()) &&
                productRepository.existsByNameAndCategoryId(productDto.getName(), productDto.getCategoryId())) {
                throw new RuntimeException("Product with name '" + productDto.getName() + "' already exists in this category");
            }

            product.setName(productDto.getName());
            product.setDescription(productDto.getDescription());
            product.setImageUrl(productDto.getImageUrl());
            product.setExpirationDate(productDto.getExpirationDate());

            Product updatedProduct = productRepository.save(product);
            return Optional.of(convertToDto(updatedProduct));
        }
        return Optional.empty();
    }

    // Delete product (soft delete)
    public boolean deleteProduct(Long id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            Product prod = product.get();
            prod.setActive(false);
            productRepository.save(prod);
            return true;
        }
        return false;
    }

    // Search products by name
    public List<ProductDto> searchProductsByName(String searchTerm) {
        List<Product> products = productRepository.searchProductsByName(searchTerm);
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Get products by category
    public List<ProductDto> getProductsByCategory(Long categoryId) {
        List<Product> products = productRepository.findByCategoryIdAndActiveTrue(categoryId);
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Lấy tất cả sản phẩm có trong 1 kho (có tồn kho > 0 hoặc có bản ghi tồn)
    public List<ProductDto> getProductsByWarehouse(Long warehouseId) {
        // Gọi inventory-service để lấy danh sách tồn theo warehouse
        String url = "http://" + inventoryServiceName + "/api/inventory/stock?warehouseId=" + warehouseId;
        StockBalanceDto[] stockBalances = restTemplate.getForObject(url, StockBalanceDto[].class);

        if (stockBalances == null || stockBalances.length == 0) {
            return java.util.Collections.emptyList();
        }

        // Lấy productIds từ productUnitId -> truy theo ProductUnit
        java.util.Set<Long> productIds = new java.util.HashSet<>();
        for (StockBalanceDto sb : stockBalances) {
            if (sb == null) continue;
            Long productUnitId = sb.productUnitId;
            if (productUnitId == null) continue;
            com.smartretail.serviceproduct.model.ProductUnit pu = productUnitRepository.findById(productUnitId).orElse(null);
            if (pu != null && pu.getProduct() != null && Boolean.TRUE.equals(pu.getActive())) {
                productIds.add(pu.getProduct().getId());
            }
        }

        if (productIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        List<Product> products = productRepository.findAllById(productIds);
        return products.stream()
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Convert entity to DTO
    private ProductDto convertToDto(Product product) {
        ProductDto dto = new ProductDto(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getImageUrl(),
            product.getExpirationDate(),
            product.getCategory().getId(),
            product.getCategory().getName(),
            product.getCreatedAt(),
            product.getUpdatedAt(),
            product.getActive()
        );

        // Lấy thông tin về đơn vị và giá hiện tại
        dto.setProductUnits(getProductUnitInfo(product.getId()));

        return dto;
    }

    // DTO dùng để nhận dữ liệu tồn kho từ inventory-service
    private static class StockBalanceDto {
        public Long productUnitId;
        public Long warehouseId;
        public Integer quantity;
        public Integer availableQuantity;
    }
    // Lấy thông tin về đơn vị và giá của sản phẩm
    private java.util.List<ProductUnitInfo> getProductUnitInfo(Long productId) {
        java.util.List<ProductUnit> productUnits = productUnitRepository.findByProductIdAndActiveTrue(productId);
        java.util.List<ProductUnitInfo> result = new java.util.ArrayList<>();

        for (ProductUnit pu : productUnits) {
            // Lấy giá hiện tại cho đơn vị này - sử dụng thời gian hiện tại
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            System.out.println("🔍 Tìm giá cho ProductUnit ID: " + pu.getId() + " tại thời gian: " + now);

            java.util.List<PriceList> allPrices = priceListRepository.findByProductUnitIdAndActiveTrue(pu.getId());
            System.out.println("📊 Tất cả giá cho ProductUnit " + pu.getId() + ": " + allPrices.size() + " records");

            PriceList currentPrice = priceListRepository.findCurrentPricesByProductUnit(pu.getId(), now)
                .stream()
                .findFirst()
                .orElse(null);

            System.out.println("💰 Giá hiện tại: " + (currentPrice != null ? currentPrice.getPrice() : "null"));

            ProductUnitInfo unitInfo = new ProductUnitInfo(
                pu.getId(),
                pu.getUnit().getId(),
                pu.getUnit().getName(),
                pu.getUnit().getDescription(),
                new java.math.BigDecimal(pu.getConversionRate()),
                currentPrice != null ? currentPrice.getPrice() : null,
                currentPrice != null ? currentPrice.getTimeStart() : null,
                currentPrice != null ? currentPrice.getTimeEnd() : null,
                pu.getIsDefault() != null ? pu.getIsDefault() : false
            );

            // Gọi inventory-service để lấy tồn kho cho mỗi productUnit
            try {
                String stockUrl = "http://" + inventoryServiceName + "/api/inventory/stock/" + pu.getId();
                StockBalanceDto[] stocks = restTemplate.getForObject(stockUrl, StockBalanceDto[].class);
                if (stocks != null && stocks.length > 0) {
                    int totalQty = 0;
                    int totalAvail = 0;
                    for (StockBalanceDto sb : stocks) {
                        if (sb == null) continue;
                        Integer qty = sb.quantity;
                        Integer avail = sb.availableQuantity;
                        if (qty != null) totalQty += qty;
                        if (avail != null) totalAvail += avail;
                    }
                    unitInfo.setQuantity(totalQty);
                    unitInfo.setAvailableQuantity(totalAvail);
                }
            } catch (Exception ex) {
                // ignore stock errors to keep product listing responsive
            }

            result.add(unitInfo);
        }

        return result;
    }
}
