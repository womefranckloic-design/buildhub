package com.buildhub.backend.dto.version;

import java.time.LocalDateTime;
import java.util.UUID;

public record VersionResponse(
        UUID id,
        Integer numero,
        LocalDateTime dateDepot,
        String hash,
        String commentaire,
        String cheminStockage,
        Long tailleOctets,
        UUID documentId,
        UUID auteurId,
        String auteurNomComplet
) {
}
