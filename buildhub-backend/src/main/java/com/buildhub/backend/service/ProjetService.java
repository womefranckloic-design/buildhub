package com.buildhub.backend.service;

import com.buildhub.backend.dto.membre.MembreProjetRequest;
import com.buildhub.backend.dto.membre.MembreProjetResponse;
import com.buildhub.backend.dto.projet.ProjetRequest;
import com.buildhub.backend.dto.projet.ProjetResponse;
import com.buildhub.backend.entity.MembreProjet;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.entity.Role;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.enums.StatutProjet;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.MembreProjetRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.RoleRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjetService {

    private final ProjetRepository projetRepository;
    private final MembreProjetRepository membreProjetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final ProjectAccessService projectAccessService;

    @Transactional
    public ProjetResponse creer(ProjetRequest request, UUID createurId) {
        Utilisateur createur = utilisateurRepository.findById(createurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + createurId));

        Projet projet = Projet.builder()
                .nom(request.nom())
                .description(request.description())
                .localisation(request.localisation())
                .createur(createur)
                .build();
        projet = projetRepository.save(projet);

        MembreProjet membre = MembreProjet.builder()
                .projet(projet)
                .utilisateur(createur)
                .role(createur.getRole())
                .build();
        membreProjetRepository.save(membre);

        return toResponse(projet);
    }

    @Transactional(readOnly = true)
    public List<ProjetResponse> listerTous() {
        return projetRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjetResponse> listerParUtilisateur(UUID utilisateurId) {
        return membreProjetRepository.findByUtilisateurId(utilisateurId).stream()
                .map(MembreProjet::getProjet)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjetResponse obtenir(UUID id) {
        return toResponse(getProjetOrThrow(id));
    }

    @Transactional
    public ProjetResponse mettreAJour(UUID id, ProjetRequest request, UUID demandeurId) {
        Projet projet = getProjetOrThrow(id);
        projectAccessService.exiger(projet.getId(), demandeurId, RoleType.INGENIEUR_CHEF_PROJET);
        projet.setNom(request.nom());
        projet.setDescription(request.description());
        projet.setLocalisation(request.localisation());
        return toResponse(projetRepository.save(projet));
    }

    @Transactional
    public ProjetResponse archiver(UUID id, UUID demandeurId) {
        Projet projet = getProjetOrThrow(id);
        projectAccessService.exiger(projet.getId(), demandeurId, RoleType.INGENIEUR_CHEF_PROJET);
        projet.setStatut(StatutProjet.ARCHIVE);
        return toResponse(projetRepository.save(projet));
    }

    @Transactional
    public MembreProjetResponse ajouterMembre(UUID projetId, MembreProjetRequest request, UUID demandeurId) {
        Projet projet = getProjetOrThrow(projetId);
        projectAccessService.exiger(projet.getId(), demandeurId, RoleType.INGENIEUR_CHEF_PROJET);
        Utilisateur utilisateur = utilisateurRepository.findById(request.utilisateurId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + request.utilisateurId()));

        if (membreProjetRepository.existsByUtilisateurIdAndProjetId(utilisateur.getId(), projetId)) {
            throw new BadRequestException("Cet utilisateur est deja membre du projet");
        }

        Role role = roleRepository.findByLibelle(request.role())
                .orElseGet(() -> roleRepository.save(Role.builder().libelle(request.role()).build()));

        MembreProjet membre = MembreProjet.builder()
                .projet(projet)
                .utilisateur(utilisateur)
                .role(role)
                .build();
        membre = membreProjetRepository.save(membre);
        return toMembreResponse(membre);
    }

    @Transactional(readOnly = true)
    public List<MembreProjetResponse> listerMembres(UUID projetId) {
        return membreProjetRepository.findByProjetId(projetId).stream().map(this::toMembreResponse).toList();
    }

    private Projet getProjetOrThrow(UUID id) {
        return projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + id));
    }

    private ProjetResponse toResponse(Projet p) {
        return new ProjetResponse(p.getId(), p.getNom(), p.getDescription(), p.getDateCreation(),
                p.getStatut(), p.getLocalisation(), p.getCreateur().getId(),
                p.getCreateur().getPrenom() + " " + p.getCreateur().getNom());
    }

    private MembreProjetResponse toMembreResponse(MembreProjet m) {
        return new MembreProjetResponse(m.getId(), m.getUtilisateur().getId(),
                m.getUtilisateur().getPrenom() + " " + m.getUtilisateur().getNom(),
                m.getRole().getLibelle(), m.getDateAjout());
    }
}
