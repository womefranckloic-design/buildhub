package com.buildhub.backend.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String erreur,
        String message,
        Map<String, String> details
) {
}
