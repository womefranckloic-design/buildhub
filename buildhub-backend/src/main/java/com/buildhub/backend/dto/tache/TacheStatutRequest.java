package com.buildhub.backend.dto.tache;

import com.buildhub.backend.enums.StatutTache;
import jakarta.validation.constraints.NotNull;

public record TacheStatutRequest(
        @NotNull(message = "Le statut est obligatoire") StatutTache statut
) {
}
