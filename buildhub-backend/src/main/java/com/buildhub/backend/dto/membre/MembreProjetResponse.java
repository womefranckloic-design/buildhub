package com.buildhub.backend.dto.membre;

import com.buildhub.backend.enums.RoleType;

import java.time.LocalDateTime;
import java.util.UUID;

public record MembreProjetResponse(
        UUID id,
        UUID utilisateurId,
        String utilisateurNomComplet,
        RoleType role,
        LocalDateTime dateAjout
) {
}
