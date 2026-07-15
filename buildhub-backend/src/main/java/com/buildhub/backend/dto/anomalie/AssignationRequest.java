package com.buildhub.backend.dto.anomalie;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignationRequest(
        @NotNull(message = "L'utilisateur assigne est obligatoire") UUID assigneAId
) {
}
