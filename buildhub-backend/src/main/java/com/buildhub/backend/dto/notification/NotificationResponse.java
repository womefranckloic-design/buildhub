package com.buildhub.backend.dto.notification;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String contenu,
        LocalDateTime dateEnvoi,
        boolean lu
) {
}
