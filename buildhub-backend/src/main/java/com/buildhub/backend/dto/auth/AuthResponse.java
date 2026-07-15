package com.buildhub.backend.dto.auth;

public record AuthResponse(
        String token,
        String type,
        UtilisateurResponse utilisateur
) {
    public AuthResponse(String token, UtilisateurResponse utilisateur) {
        this(token, "Bearer", utilisateur);
    }
}
