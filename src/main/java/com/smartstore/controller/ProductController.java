package com.smartstore.controller;

import com.smartstore.dto.request.ProductRequest;
import com.smartstore.dto.response.ApiResponse;
import com.smartstore.dto.response.PageResponse;
import com.smartstore.dto.response.ProductResponse;
import com.smartstore.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * ============================================================
 *  PRODUCT CONTROLLER
 * ============================================================
 *
 *  Demonstrates:
 *  1. @GetMapping / @PostMapping / @PutMapping / @DeleteMapping
 *     → HTTP method-specific mapping shortcuts
 *
 *  2. @PathVariable   → extract value from URL path  (/products/{id})
 *
 *  3. @RequestParam   → extract query parameters (?page=0&size=10)
 *     with defaultValue → optional params with fallback
 *
 *  4. @PreAuthorize   → METHOD-LEVEL security (requires @EnableMethodSecurity)
 *     Evaluated BEFORE the method runs.
 *     hasRole('ADMIN')     → checks ROLE_ADMIN authority
 *     hasAnyRole(...)      → checks any of the listed roles
 *     isAuthenticated()    → any logged-in user
 *     #id == principal.id  → SpEL: check ownership (Spring Expression Language)
 *
 *  5. ResponseEntity  → control status codes explicitly
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog management")
public class ProductController {

    private final ProductService productService;

    // ── Public Endpoints (no auth required — see SecurityConfig) ──

    @GetMapping
    @Operation(summary = "Search products", description = "Dynamic search with filters and pagination")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PageResponse<ProductResponse> result = productService.searchProducts(
                name, minPrice, maxPrice, categoryId, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

//    Using DTO and @ModelAttribute instead of @RequestParam
//    public class ProductSearchRequest {
//        private String name;
//        private BigDecimal minPrice;
//        private BigDecimal maxPrice;
//        private Long categoryId;
//
//        private int page = 0;
//        private int size = 10;
//        private String sortBy = "createdAt";
//        private String sortDir = "desc";
//    }
//    @GetMapping
//    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> searchProducts(
//            @ModelAttribute ProductSearchRequest request) {
//
//        return ResponseEntity.ok(ApiResponse.success(
//                productService.searchProducts(request)
//        ));
//    }


    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProductById(id)));
    }

    @GetMapping("/featured")
    @Operation(summary = "Get top 10 featured products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getFeatured() {
        return ResponseEntity.ok(ApiResponse.success(productService.getFeaturedProducts()));
    }

    // ── Admin-Only Endpoints ───────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")          // Only ADMIN can create products
    @Operation(summary = "Create product [ADMIN]")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse product = productService.createProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")          // Only ADMIN can update products
    @Operation(summary = "Update product [ADMIN]")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse updated = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")          // Only ADMIN can delete products
    @Operation(summary = "Delete product [ADMIN]")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully"));
    }
}
