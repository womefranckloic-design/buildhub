package com.buildhub.backend.dto.anomalie;

import com.buildhub.backend.enums.Priorite;
import com.buildhub.backend.enums.StatutAnomalie;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnomalieResponse(
        UUID id,
        String titre,
        String description,
        StatutAnomalie statut,
        Priorite priorite,
        LocalDateTime dateSignalement,
        LocalDateTime dateCloture,
        Double positionX,
        Double positionY,
        String photoUrl,
        UUID projetId,
        UUID signaleParId,
        String signaleParNomComplet,
        UUID assigneAId,
        String assigneANomComplet
) {
}
