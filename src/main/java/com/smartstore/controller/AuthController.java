package com.smartstore.controller;

import com.smartstore.dto.request.LoginRequest;
import com.smartstore.dto.request.RegisterRequest;
import com.smartstore.dto.response.ApiResponse;
import com.smartstore.dto.response.AuthResponse;
import com.smartstore.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ============================================================
 *  AUTH CONTROLLER
 * ============================================================
 *
 *  Demonstrates:
 *  1. @RestController     = @Controller + @ResponseBody
 *     → Every method return value is serialized to JSON automatically
 *
 *  2. @RequestMapping     → base URL prefix for all methods in class
 *
 *  3. @PostMapping        → HTTP POST handler
 *
 *  4. @RequestBody        → deserialize JSON body into Java object
 *
 *  5. @Valid              → trigger Bean Validation on the DTO
 *     (MethodArgumentNotValidException if validation fails →
 *      caught by GlobalExceptionHandler)
 *
 *  6. ResponseEntity<T>   → full control over status code + headers + body
 *
 *  7. ApiResponse<T>      → our custom wrapper for consistent JSON shape
 *
 *  8. @Tag / @Operation   → Swagger/OpenAPI documentation annotations
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register and login endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates account and returns JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse authResponse = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", authResponse));
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate and receive JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }
}
