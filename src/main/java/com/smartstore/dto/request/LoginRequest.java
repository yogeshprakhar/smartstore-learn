package com.smartstore.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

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
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
