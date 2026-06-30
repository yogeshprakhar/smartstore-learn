package com.smartstore.service;

import com.smartstore.config.CacheConfig;
import com.smartstore.dto.request.ProductRequest;
import com.smartstore.dto.response.PageResponse;
import com.smartstore.dto.response.ProductResponse;
import com.smartstore.entity.Category;
import com.smartstore.entity.Product;
import com.smartstore.exception.ResourceNotFoundException;
import com.smartstore.mapper.ProductMapper;
import com.smartstore.repository.CategoryRepository;
import com.smartstore.repository.ProductRepository;
import com.smartstore.repository.ProductSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * ============================================================
 *  PRODUCT SERVICE
 * ============================================================
 *
 *  Demonstrates:
 *  1. @Transactional(readOnly = true)  → read-only tx optimization
 *  2. @Transactional                   → write tx with rollback on exception
 *  3. @Cacheable                       → cache method result
 *  4. @CacheEvict / @CachePut          → invalidate / update cache
 *  5. @Caching                         → combine multiple cache annotations
 *  6. Specification API                → dynamic WHERE clause building
 *  7. Pageable                         → pagination + sorting
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)   // Default: all methods are read-only transactions
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    // ── Read Operations ───────────────────────────────────────────

    /**
     * @Cacheable: checks cache first; if cache miss → runs method → stores result.
     * Key: "products::1" (cache name + "::") + id argument
     *
     * IMPORTANT: Only cache reads, not writes!
     */
    @Cacheable(value = CacheConfig.CACHE_PRODUCTS, key = "#id")
    public ProductResponse getProductById(Long id) {
        log.debug("Cache miss — loading product {} from DB", id);
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return productMapper.toResponse(product);
    }

    /**
     * Dynamic search with Specification + Pagination.
     *
     * Pageable carries: page number, page size, sort field + direction.
     * Returns Page<T> which contains content + metadata (totalElements, etc.)
     */
    public PageResponse<ProductResponse> searchProducts(
            String name,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        // Build Sort dynamically — direction from query param
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Build Specification dynamically — only adds WHERE clauses for non-null params
        Specification<Product> spec = ProductSpecification.withFilters(
                name, minPrice, maxPrice, categoryId, true);

        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Convert Page<Entity> → PageResponse<DTO>
        return PageResponse.from(productPage.map(productMapper::toResponse));
    }

    // ── Write Operations ──────────────────────────────────────────

    /**
     * @Transactional (without readOnly) → write transaction.
     * Rolls back automatically if any RuntimeException is thrown.
     *
     * @CacheEvict → clears the products cache after creating a new product.
     * allEntries = true → clear ALL keys in "products" cache (since search results changed).
     */
    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_PRODUCTS, allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .imageUrl(request.getImageUrl())
                .category(category)
                .active(true)
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created: {} (id={})", saved.getName(), saved.getId());
        return productMapper.toResponse(saved);
    }

    /**
     * @CachePut → always runs the method AND updates the cache with the new value.
     * (Unlike @Cacheable which skips the method on cache hit)
     *
     * @Caching → lets you combine multiple cache annotations on one method.
     */
    @Transactional
    @Caching(
        put  = @CachePut(value = CacheConfig.CACHE_PRODUCTS, key = "#id"),
        evict = @CacheEvict(value = CacheConfig.CACHE_PRODUCTS, allEntries = true)
    )
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        // JPA Dirty Checking: no explicit save() needed!
        // Hibernate detects changes to managed entity and auto-generates UPDATE SQL on tx commit.
        log.info("Product updated: id={}", id);
        return productMapper.toResponse(product);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_PRODUCTS, key = "#id")
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        productRepository.delete(product); // triggers @SQLDelete (soft delete)
        log.info("Product soft-deleted: id={}", id);
    }

    @Cacheable(value = CacheConfig.CACHE_PRODUCTS, key = "'featured'")
    public List<ProductResponse> getFeaturedProducts() {
        return productMapper.toResponseList(
                productRepository.findTop10ByActiveTrueOrderByCreatedAtDesc()
        );
    }
}
