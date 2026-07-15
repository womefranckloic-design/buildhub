package com.buildhub.backend.dto.revision;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RevisionRequest(
        @NotBlank(message = "Le titre est obligatoire") String titre,
        String description,
        @NotNull(message = "La version de base est obligatoire") UUID versionBaseId,
        @NotNull(message = "La version proposee est obligatoire") UUID versionProposeeId
) {
}
