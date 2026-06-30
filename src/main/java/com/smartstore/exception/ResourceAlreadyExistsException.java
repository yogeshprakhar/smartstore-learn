package com.smartstore.exception;

// ─────────────────────────────────────────────
//  409 Conflict (duplicate resource)
// ─────────────────────────────────────────────
//@ResponseStatus(HttpStatus.CONFLICT)

public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) { super(message); }
}
