package com.buildhub.backend.dto.projet;

import jakarta.validation.constraints.NotBlank;

public record ProjetRequest(
        @NotBlank(message = "Le nom du projet est obligatoire") String nom,
        String description,
        String localisation
) {
}
