package com.smartstore.enums;

/**
 * Order Status — State Machine
 *
 * Valid transitions:
 *   PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
 *   Any state → CANCELLED (business rule enforced in OrderService)
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED
}
