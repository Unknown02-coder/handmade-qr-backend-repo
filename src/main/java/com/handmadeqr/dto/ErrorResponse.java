package com.handmadeqr.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        boolean success,
        int status,
        String code,
        String message,
        String path,
        LocalDateTime timestamp,
        Map<String, String> errors
) {
    public static ErrorResponse of(int status, String code, String message, String path) {
        return new ErrorResponse(false, status, code, message, path, LocalDateTime.now(), Map.of());
    }

    public static ErrorResponse of(
            int status,
            String code,
            String message,
            String path,
            Map<String, String> errors
    ) {
        return new ErrorResponse(false, status, code, message, path, LocalDateTime.now(), errors);
    }
}
