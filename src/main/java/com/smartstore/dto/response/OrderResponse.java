package com.smartstore.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.smartstore.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================================
 *  RESPONSE DTOs
 * ============================================================
 *
 *  @JsonInclude(NON_NULL) → skips null fields in JSON output (cleaner API)
 *
 *  Never expose entity classes directly in API responses — always use DTOs:
 *  - Avoids leaking internal DB structure
 *  - Prevents infinite loops in bidirectional relationships
 *  - Allows versioning your API independently from the DB
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;
    private ShippingAddressResponse shippingAddress;
    private String notes;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingAddressResponse {
        private String street;
        private String city;
        private String state;
        private String zipCode;
        private String country;
    }
}
