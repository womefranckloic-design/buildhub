package com.buildhub.backend.dto.tache;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record TacheRequest(
        @NotBlank(message = "Le titre est obligatoire") String titre,
        String description,
        @NotNull(message = "Le projet est obligatoire") UUID projetId,
        UUID responsableId,
        LocalDate echeance
) {
}
