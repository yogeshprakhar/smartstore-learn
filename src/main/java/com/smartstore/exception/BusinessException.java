package com.smartstore.exception;

/**
 * ============================================================
 *  CUSTOM EXCEPTIONS
 * ============================================================
 *
 *  Best practice: create domain-specific exceptions rather than
 *  throwing generic RuntimeException everywhere.
 *
 *  @ResponseStatus → if not caught by GlobalExceptionHandler,
 *  Spring will automatically use this HTTP status.
 *
 *  All exceptions extend RuntimeException (unchecked):
 *  - No forced try-catch at call sites
 *  - GlobalExceptionHandler catches all of them centrally
 */

// ─────────────────────────────────────────────
//  400 Bad Request (business rule violation)
// ─────────────────────────────────────────────
//@ResponseStatus(HttpStatus.BAD_REQUEST)

public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
