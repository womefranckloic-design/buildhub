package com.buildhub.backend.dto.projet;

import com.buildhub.backend.enums.StatutProjet;

import java.time.LocalDateTime;
import java.util.UUID;

public record ProjetResponse(
        UUID id,
        String nom,
        String description,
        LocalDateTime dateCreation,
        StatutProjet statut,
        String localisation,
        UUID createurId,
        String createurNomComplet
) {
}
