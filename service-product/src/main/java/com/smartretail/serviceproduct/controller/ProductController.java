package com.smartretail.serviceproduct.controller;

import com.smartretail.serviceproduct.dto.ProductDto;
import com.smartretail.serviceproduct.service.ProductService;
import com.smartretail.serviceproduct.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ImageService imageService;

    // POST /api/products - Create new product
    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody ProductDto productDto) {
        try {
            ProductDto createdProduct = productService.createProduct(productDto);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product created successfully");
            response.put("data", createdProduct);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error creating product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // POST /api/products/with-image - Create new product with image
    @PostMapping("/with-image")
    public ResponseEntity<?> createProductWithImage(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "expirationDate", required = false) String expirationDate,
            @RequestParam(value = "defaultUnitId", required = false) Long defaultUnitId,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            // Tạo ProductDto
            ProductDto productDto = new ProductDto();
            productDto.setName(name);
            productDto.setDescription(description);
            productDto.setCategoryId(categoryId);

            if (expirationDate != null && !expirationDate.trim().isEmpty()) {
                productDto.setExpirationDate(java.time.LocalDate.parse(expirationDate));
            }


            if (defaultUnitId != null) {
                productDto.setDefaultUnitId(defaultUnitId);
            }

            // Xử lý ảnh nếu có
            if (image != null && !image.isEmpty()) {
                try {
                    String imagePath = imageService.uploadProductImage(image);
                    productDto.setImageUrl(imagePath);
                } catch (Exception e) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "Lỗi khi upload ảnh: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }

            // Tạo sản phẩm
            ProductDto createdProduct = productService.createProduct(productDto);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Sản phẩm đã được tạo thành công với ảnh");
            response.put("data", createdProduct);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Lỗi khi tạo sản phẩm: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products - Get all products with pagination and filters
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId) {
        try {
            Page<ProductDto> products = productService.getAllProducts(name, categoryId, page, size);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", products.getContent());
            response.put("totalElements", products.getTotalElements());
            response.put("totalPages", products.getTotalPages());
            response.put("currentPage", products.getNumber());
            response.put("size", products.getSize());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error retrieving products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products/{id} - Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        try {
            Optional<ProductDto> product = productService.getProductById(id);
            if (product.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data", product.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Product not found with id: " + id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error retrieving product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products/by-code/{code} - Lookup product by barcode/QR code
    @GetMapping("/by-code/{code}")
    public ResponseEntity<?> getProductByCode(@PathVariable String code) {
        try {
            ProductDto dto = productService.getProductByCode(code);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", dto);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ===== Barcode admin APIs =====
    @PostMapping("/units/{productUnitId}/barcodes")
    public ResponseEntity<?> addBarcode(@PathVariable Long productUnitId, @RequestBody Map<String, String> body) {
        try {
            String code = body.getOrDefault("code", "");
            String type = body.getOrDefault("type", "");
            var saved = productService.addBarcode(productUnitId, code, type);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/barcodes/{id}")
    public ResponseEntity<?> deleteBarcode(@PathVariable Long id) {
        try {
            productService.deleteBarcode(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Barcode deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // PUT /api/products/{id} - Update product
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDto) {
        try {
            Optional<ProductDto> updatedProduct = productService.updateProduct(id, productDto);
            if (updatedProduct.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Product updated successfully");
                response.put("data", updatedProduct.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Product not found with id: " + id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error updating product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // PUT /api/products/{id}/image - Update product image
    @PutMapping("/{id}/image")
    public ResponseEntity<?> updateProductImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        try {
            // Kiểm tra sản phẩm có tồn tại không
            Optional<ProductDto> existingProduct = productService.getProductById(id);
            if (!existingProduct.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Không tìm thấy sản phẩm với ID: " + id);
                return ResponseEntity.notFound().build();
            }

            // Xóa ảnh cũ nếu có
            ProductDto currentProduct = existingProduct.get();
            if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().trim().isEmpty()) {
                try {
                    imageService.deleteProductImage(currentProduct.getImageUrl());
                } catch (Exception e) {
                    System.err.println("Không thể xóa ảnh cũ: " + e.getMessage());
                }
            }

            // Upload ảnh mới
            String newImagePath = imageService.uploadProductImage(image);

            // Cập nhật sản phẩm với ảnh mới
            ProductDto updateDto = new ProductDto();
            updateDto.setName(currentProduct.getName());
            updateDto.setDescription(currentProduct.getDescription());
            updateDto.setImageUrl(newImagePath);
            updateDto.setExpirationDate(currentProduct.getExpirationDate());
            updateDto.setCategoryId(currentProduct.getCategoryId());

            Optional<ProductDto> updatedProduct = productService.updateProduct(id, updateDto);

            if (updatedProduct.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Ảnh sản phẩm đã được cập nhật thành công");
                response.put("data", updatedProduct.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Không thể cập nhật sản phẩm");
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Lỗi khi cập nhật ảnh sản phẩm: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // DELETE /api/products/{id} - Delete product (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            boolean deleted = productService.deleteProduct(id);
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Product deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Product not found with id: " + id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error deleting product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products/search - Search products by name
    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(@RequestParam String q) {
        try {
            List<ProductDto> products = productService.searchProductsByName(q);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", products);
            response.put("total", products.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error searching products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products/category/{categoryId} - Get products by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getProductsByCategory(@PathVariable Long categoryId) {
        try {
            List<ProductDto> products = productService.getProductsByCategory(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", products);
            response.put("total", products.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error retrieving products by category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GET /api/products/warehouse/{warehouseId} - Get products available in a specific warehouse
    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<?> getProductsByWarehouse(@PathVariable Long warehouseId) {
        try {
            List<ProductDto> products = productService.getProductsByWarehouse(warehouseId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", products);
            response.put("total", products.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error retrieving products by warehouse: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
