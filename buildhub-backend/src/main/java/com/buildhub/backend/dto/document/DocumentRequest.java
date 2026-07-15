package com.buildhub.backend.dto.document;

import com.buildhub.backend.enums.TypeFichier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DocumentRequest(
        @NotBlank(message = "Le nom du document est obligatoire") String nom,
        @NotNull(message = "Le type de fichier est obligatoire") TypeFichier typeFichier,
        @NotNull(message = "Le projet est obligatoire") UUID projetId
) {
}
