package com.smartstore.exception;

// ─────────────────────────────────────────────
//  422 Insufficient Stock
// ─────────────────────────────────────────────
//@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int available, int requested) {
        super(String.format("Insufficient stock for '%s': available=%d, requested=%d",
                productName, available, requested));
    }
}
