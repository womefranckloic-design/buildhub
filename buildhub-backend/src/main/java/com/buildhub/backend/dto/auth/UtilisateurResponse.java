package com.buildhub.backend.dto.auth;

import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.enums.StatutUtilisateur;

import java.util.UUID;

public record UtilisateurResponse(
        UUID id,
        String nom,
        String prenom,
        String email,
        String telephone,
        RoleType role,
        StatutUtilisateur statut
) {
}
