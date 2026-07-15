package com.buildhub.backend.dto.anomalie;

import com.buildhub.backend.enums.Priorite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AnomalieRequest(
        @NotBlank(message = "Le titre est obligatoire") String titre,
        String description,
        @NotNull(message = "Le projet est obligatoire") UUID projetId,
        Priorite priorite,
        Double positionX,
        Double positionY,
        String photoUrl
) {
}
