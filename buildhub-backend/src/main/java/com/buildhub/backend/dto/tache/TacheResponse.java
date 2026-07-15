package com.buildhub.backend.dto.tache;

import com.buildhub.backend.enums.StatutTache;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TacheResponse(
        UUID id,
        String titre,
        String description,
        StatutTache statut,
        LocalDate echeance,
        LocalDateTime dateCreation,
        UUID projetId,
        UUID responsableId,
        String responsableNomComplet
) {
}
