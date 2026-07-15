package com.buildhub.backend.dto.membre;

import com.buildhub.backend.enums.RoleType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MembreProjetRequest(
        @NotNull(message = "L'utilisateur est obligatoire") UUID utilisateurId,
        @NotNull(message = "Le role est obligatoire") RoleType role
) {
}
