package com.buildhub.backend.dto.document;

import com.buildhub.backend.enums.TypeFichier;

import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String nom,
        TypeFichier typeFichier,
        UUID projetId,
        LocalDateTime dateCreation,
        int nombreVersions
) {
}
