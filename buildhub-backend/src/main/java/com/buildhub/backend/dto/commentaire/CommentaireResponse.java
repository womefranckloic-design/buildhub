package com.buildhub.backend.dto.commentaire;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommentaireResponse(
        UUID id,
        String contenu,
        LocalDateTime dateCreation,
        Double positionX,
        Double positionY,
        UUID revisionId,
        UUID auteurId,
        String auteurNomComplet
) {
}
