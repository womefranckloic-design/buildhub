package com.buildhub.backend.dto.commentaire;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CommentaireRequest(
        @NotBlank(message = "Le contenu est obligatoire") String contenu,
        @NotNull(message = "La revision est obligatoire") UUID revisionId,
        Double positionX,
        Double positionY
) {
}
