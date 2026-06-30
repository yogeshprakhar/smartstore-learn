package com.smartstore.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ============================================================
 *  REQUEST DTOs — Spring Validation (@Valid)
 * ============================================================
 *
 *  DTOs (Data Transfer Objects) separate API contract from DB model.
 *  @Valid on controller method triggers constraint validation.
 *
 *  Common annotations:
 *  @NotNull       → field cannot be null
 *  @NotBlank      → string cannot be null or whitespace
 *  @Email         → must be valid email format
 *  @Size          → length constraints
 *  @Min / @Max    → numeric range
 *  @Positive      → must be > 0
 */

@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 200)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Invalid price format")
    private BigDecimal price;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stockQuantity;

    private String imageUrl;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
}
