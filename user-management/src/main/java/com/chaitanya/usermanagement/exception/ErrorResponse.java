package com.chaitanya.usermanagement.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error body returned by the API.
 * "errors" is only filled for validation failures (field -> message).
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> errors
) {
}
