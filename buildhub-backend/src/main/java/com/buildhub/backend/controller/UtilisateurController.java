package com.buildhub.backend.controller;

import com.buildhub.backend.dto.auth.UtilisateurResponse;
import com.buildhub.backend.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    /**
     * Recherche par nom, prenom ou email (2 caracteres minimum), utilisee
     * notamment pour l'ajout d'un membre a un projet.
     */
    @GetMapping
    public List<UtilisateurResponse> rechercher(@RequestParam(required = false) String q) {
        return utilisateurService.rechercher(q);
    }
}
