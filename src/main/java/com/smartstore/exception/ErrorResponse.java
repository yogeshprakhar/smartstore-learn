package com.smartstore.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response shape returned by GlobalExceptionHandler.
 * @JsonInclude(NON_NULL) — fieldErrors only appears when there are validation errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;

    // Only present for validation errors
    private Map<String, String> fieldErrors;
}
