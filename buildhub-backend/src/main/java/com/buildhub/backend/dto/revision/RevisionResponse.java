package com.buildhub.backend.dto.revision;

import com.buildhub.backend.enums.StatutRevision;

import java.time.LocalDateTime;
import java.util.UUID;

public record RevisionResponse(
        UUID id,
        String titre,
        String description,
        StatutRevision statut,
        LocalDateTime dateCreation,
        LocalDateTime dateDecision,
        String motifDecision,
        UUID versionBaseId,
        Integer versionBaseNumero,
        UUID versionProposeeId,
        Integer versionProposeeNumero,
        UUID auteurId,
        String auteurNomComplet,
        UUID validePartId,
        String validePartNomComplet
) {
}
