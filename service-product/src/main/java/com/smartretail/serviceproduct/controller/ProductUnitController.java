package com.smartretail.serviceproduct.controller;

import com.smartretail.serviceproduct.dto.ProductUnitDto;
import com.smartretail.serviceproduct.service.ProductUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/units")
@CrossOrigin(origins = "*")
public class ProductUnitController {

    @Autowired
    private ProductUnitService productUnitService;

    // Thêm đơn vị tính mới cho sản phẩm
    @PostMapping
    public ResponseEntity<?> addProductUnit(@PathVariable Long productId, @RequestBody ProductUnitDto productUnitDto) {
        try {
            productUnitDto.setProductId(productId);
            ProductUnitDto savedProductUnit = productUnitService.addProductUnit(productUnitDto);
            return ResponseEntity.ok(new ApiResponse(true, "Product unit added successfully", savedProductUnit));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Lấy danh sách đơn vị tính của sản phẩm
    @GetMapping
    public ResponseEntity<?> getProductUnits(@PathVariable Long productId) {
        try {
            List<ProductUnitDto> productUnits = productUnitService.getProductUnitsByProductId(productId);
            return ResponseEntity.ok(new ApiResponse(true, "Product units retrieved successfully", productUnits));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Cập nhật đơn vị tính
    @PutMapping("/{unitId}")
    public ResponseEntity<?> updateProductUnit(@PathVariable Long productId, @PathVariable Long unitId, @RequestBody ProductUnitDto productUnitDto) {
        try {
            productUnitDto.setId(unitId);
            productUnitDto.setProductId(productId);
            ProductUnitDto updatedProductUnit = productUnitService.updateProductUnit(unitId, productUnitDto);
            return ResponseEntity.ok(new ApiResponse(true, "Product unit updated successfully", updatedProductUnit));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Xóa đơn vị tính
    @DeleteMapping("/{unitId}")
    public ResponseEntity<?> deleteProductUnit(@PathVariable Long productId, @PathVariable Long unitId) {
        try {
            boolean deleted = productUnitService.deleteProductUnit(unitId);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse(true, "Product unit deleted successfully", null));
            } else {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Failed to delete product unit", null));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Lấy đơn vị tính theo ID (cho Order Service)
    @GetMapping("/{unitId}")
    public ResponseEntity<?> getProductUnitById(@PathVariable Long productId, @PathVariable Long unitId) {
        try {
            ProductUnitDto productUnit = productUnitService.getProductUnitById(unitId);
            if (productUnit != null) {
                return ResponseEntity.ok(new ApiResponse(true, "Product unit retrieved successfully", productUnit));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Đặt đơn vị tính làm mặc định cho sản phẩm
    @PutMapping("/{unitId}/make-default")
    public ResponseEntity<?> makeDefault(@PathVariable Long productId, @PathVariable Long unitId) {
        try {
            ProductUnitDto dto = productUnitService.makeDefaultUnit(productId, unitId);
            return ResponseEntity.ok(new ApiResponse(true, "Default unit set successfully", dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Inner class cho API response
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;

        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}
