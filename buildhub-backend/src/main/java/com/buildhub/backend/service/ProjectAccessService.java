package com.buildhub.backend.service;

import com.buildhub.backend.entity.MembreProjet;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.exception.ForbiddenException;
import com.buildhub.backend.repository.MembreProjetRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

/**
 * Centralise les regles d'autorisation "qui peut faire quoi sur quel projet".
 *
 * Trois niveaux de bypass, du plus large au plus specifique :
 *  1. ADMINISTRATEUR (role global) : acces total, tous projets confondus.
 *  2. Createur du projet : garde toujours la main sur SON projet, quel que
 *     soit son role professionnel (un Architecte createur reste gestionnaire
 *     de son propre projet).
 *  3. Role du membre AU SEIN DU PROJET (MembreProjet.role) : c'est ce role
 *     projet-par-projet qui est compare a la liste des roles autorises,
 *     jamais le role global de l'utilisateur.
 */
@Service
@RequiredArgsConstructor
public class ProjectAccessService {

    private final MembreProjetRepository membreProjetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProjetRepository projetRepository;

    @Transactional(readOnly = true)
    public RoleType roleDans(UUID projetId, UUID utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ForbiddenException("Utilisateur introuvable"));
        if (utilisateur.getRole().getLibelle() == RoleType.ADMINISTRATEUR) {
            return RoleType.ADMINISTRATEUR;
        }
        return membreProjetRepository.findByUtilisateurIdAndProjetId(utilisateurId, projetId)
                .map(MembreProjet::getRole)
                .map(com.buildhub.backend.entity.Role::getLibelle)
                .orElse(null);
    }

    private boolean estCreateur(UUID projetId, UUID utilisateurId) {
        return projetRepository.findById(projetId)
                .map(Projet::getCreateur)
                .map(Utilisateur::getId)
                .map(id -> id.equals(utilisateurId))
                .orElse(false);
    }

    /**
     * Leve une ForbiddenException si l'utilisateur n'est ni administrateur,
     * ni createur du projet, ni titulaire (dans ce projet) d'un des roles autorises.
     */
    @Transactional(readOnly = true)
    public void exiger(UUID projetId, UUID utilisateurId, RoleType... rolesAutorises) {
        RoleType role = roleDans(projetId, utilisateurId);
        if (role == RoleType.ADMINISTRATEUR) return;
        if (estCreateur(projetId, utilisateurId)) return;
        Set<RoleType> autorises = Set.of(rolesAutorises);
        if (role == null || !autorises.contains(role)) {
            throw new ForbiddenException(
                    "Votre role sur ce projet ne permet pas cette action (roles autorises : " + autorises + ")");
        }
    }

    @Transactional(readOnly = true)
    public void exigerMembre(UUID projetId, UUID utilisateurId) {
        RoleType role = roleDans(projetId, utilisateurId);
        if (role == null && !estCreateur(projetId, utilisateurId)) {
            throw new ForbiddenException("Vous n'etes pas membre de ce projet");
        }
    }
}
