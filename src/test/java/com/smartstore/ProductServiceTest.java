package com.smartstore.service;

import com.smartstore.dto.request.ProductRequest;
import com.smartstore.dto.response.ProductResponse;
import com.smartstore.entity.Category;
import com.smartstore.entity.Product;
import com.smartstore.exception.ResourceNotFoundException;
import com.smartstore.mapper.ProductMapper;
import com.smartstore.repository.CategoryRepository;
import com.smartstore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ============================================================
 *  UNIT TEST — ProductService
 * ============================================================
 *
 *  Unit tests test ONE class in isolation.
 *  All dependencies are MOCKED (no Spring context, no DB, fast!).
 *
 *  @ExtendWith(MockitoExtension.class)
 *    → activates Mockito annotations (@Mock, @InjectMocks)
 *    → no need for MockitoAnnotations.openMocks(this)
 *
 *  @Mock        → creates a Mockito mock (all methods return default values)
 *  @InjectMocks → creates the real object and injects @Mock fields into it
 *
 *  Core Mockito methods:
 *    when(mock.method()).thenReturn(value)  → stub return value
 *    when(mock.method()).thenThrow(ex)      → stub exception
 *    verify(mock).method(args)             → assert method was called
 *    verify(mock, never()).method()        → assert method was never called
 *    verify(mock, times(2)).method()       → assert called exactly N times
 *
 *  AssertJ (fluent assertions — much more readable than JUnit's assertEquals):
 *    assertThat(value).isEqualTo(expected)
 *    assertThat(value).isNotNull()
 *    assertThatThrownBy(() -> ...).isInstanceOf(MyException.class)
 *
 *  @Nested → groups related tests (better organisation, shared context)
 *  @DisplayName → human-readable test names in IDE and CI reports
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    private Category testCategory;
    private Product  testProduct;
    private ProductResponse testProductResponse;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L).name("Electronics").build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(BigDecimal.valueOf(99.99))
                .stockQuantity(10)
                .category(testCategory)
                .active(true)
                .build();

        testProductResponse = new ProductResponse();
        testProductResponse.setId(1L);
        testProductResponse.setName("Test Product");
        testProductResponse.setPrice(BigDecimal.valueOf(99.99));
    }

    // ── getProductById ────────────────────────────────────────────

    @Nested
    @DisplayName("getProductById()")
    class GetProductById {

        @Test
        @DisplayName("should return product when found")
        void shouldReturnProduct_whenFound() {
            // ARRANGE — set up mock behavior
            when(productRepository.findByIdWithCategory(1L))
                    .thenReturn(Optional.of(testProduct));
            when(productMapper.toResponse(testProduct))
                    .thenReturn(testProductResponse);

            // ACT — call the method under test
            ProductResponse result = productService.getProductById(1L);

            // ASSERT — verify the outcome
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Test Product");

            // Verify the repository was called exactly once with the right argument
            verify(productRepository, times(1)).findByIdWithCategory(1L);
            verify(productMapper, times(1)).toResponse(testProduct);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when product not found")
        void shouldThrow_whenProductNotFound() {
            // ARRANGE
            when(productRepository.findByIdWithCategory(999L))
                    .thenReturn(Optional.empty());

            // ACT + ASSERT — verify exception is thrown
            assertThatThrownBy(() -> productService.getProductById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");

            // Ensure mapper was never called (shouldn't map when not found)
            verify(productMapper, never()).toResponse(any());
        }
    }

    // ── createProduct ─────────────────────────────────────────────

    @Nested
    @DisplayName("createProduct()")
    class CreateProduct {

        @Test
        @DisplayName("should create and return product when valid request")
        void shouldCreateProduct_whenValidRequest() {
            // ARRANGE
            ProductRequest request = new ProductRequest();
            request.setName("New Product");
            request.setPrice(BigDecimal.valueOf(149.99));
            request.setStockQuantity(50);
            request.setCategoryId(1L);

            when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
            when(productRepository.save(any(Product.class))).thenReturn(testProduct);
            when(productMapper.toResponse(testProduct)).thenReturn(testProductResponse);

            // ACT
            ProductResponse result = productService.createProduct(request);

            // ASSERT
            assertThat(result).isNotNull();
            // Verify save was called (we don't care about exact args here — any Product is fine)
            verify(productRepository).save(any(Product.class));
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when category not found")
        void shouldThrow_whenCategoryNotFound() {
            // ARRANGE
            ProductRequest request = new ProductRequest();
            request.setCategoryId(999L);

            when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

            // ACT + ASSERT
            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");

            // Product should never be saved if category not found
            verify(productRepository, never()).save(any());
        }
    }
}
