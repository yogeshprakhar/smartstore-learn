package com.smartstore.repository;

import com.smartstore.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * ============================================================
 *  PRODUCT REPOSITORY
 * ============================================================
 *
 *  Demonstrates:
 *  - Pagination: Page<Product> findBy...(Pageable pageable)
 *  - JPQL with JOIN FETCH to solve N+1 problem
 *  - JpaSpecificationExecutor for dynamic search filters
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // Paginated query — caller passes Pageable(page, size, sort)
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // JOIN FETCH solves N+1: loads product + category in a single SQL query
    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id")
    java.util.Optional<Product> findByIdWithCategory(@Param("id") Long id);

    // Between for price range filtering
    Page<Product> findByPriceBetweenAndActiveTrue(
        BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Top N results
    List<Product> findTop10ByActiveTrueOrderByCreatedAtDesc();

    // Existence check (efficient COUNT query)
    boolean existsByCategoryId(Long categoryId);
}
