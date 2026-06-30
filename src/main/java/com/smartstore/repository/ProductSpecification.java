package com.smartstore.repository;

import com.smartstore.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  PRODUCT SPECIFICATION — Spring Data JPA Specification API
 * ============================================================
 *
 *  Specification<T> enables dynamic, type-safe WHERE clauses.
 *  Combine multiple specs with .and() / .or() to build complex queries
 *  without writing different repository methods for every filter combo.
 *
 *  Usage in service:
 *    Specification<Product> spec = ProductSpecification.withFilters(name, minPrice, maxPrice, categoryId);
 *    productRepository.findAll(spec, pageable);
 */
public class ProductSpecification {

    public static Specification<Product> withFilters(
            String name,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            Boolean active
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only add predicates for non-null values (dynamic!)
            if (name != null && !name.isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                    )
                );
            }

            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            if (active != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), active));
            }

            // Combine all predicates with AND
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
