package com.buildhub.backend.service;

import com.buildhub.backend.dto.tache.TacheRequest;
import com.buildhub.backend.dto.tache.TacheResponse;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.entity.Tache;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.enums.StatutTache;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.TacheRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TacheService {

    private final TacheRepository tacheRepository;
    private final ProjetRepository projetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;

    @Transactional
    public TacheResponse creer(TacheRequest request) {
        Projet projet = projetRepository.findById(request.projetId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + request.projetId()));

        Utilisateur responsable = null;
        if (request.responsableId() != null) {
            responsable = utilisateurRepository.findById(request.responsableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + request.responsableId()));
        }

        Tache tache = Tache.builder()
                .titre(request.titre())
                .description(request.description())
                .echeance(request.echeance())
                .projet(projet)
                .responsable(responsable)
                .build();
        tache = tacheRepository.save(tache);

        if (responsable != null) {
            notificationService.notifier(responsable, "Une nouvelle tache vous a ete assignee : \"" + tache.getTitre() + "\"");
        }

        return toResponse(tache);
    }

    @Transactional
    public TacheResponse changerStatut(UUID id, StatutTache statut) {
        Tache tache = getTacheOrThrow(id);
        tache.setStatut(statut);
        return toResponse(tacheRepository.save(tache));
    }

    @Transactional(readOnly = true)
    public List<TacheResponse> listerParProjet(UUID projetId) {
        return tacheRepository.findByProjetId(projetId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TacheResponse> listerParResponsable(UUID responsableId) {
        return tacheRepository.findByResponsableId(responsableId).stream().map(this::toResponse).toList();
    }

    private Tache getTacheOrThrow(UUID id) {
        return tacheRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tache introuvable : " + id));
    }

    private TacheResponse toResponse(Tache t) {
        return new TacheResponse(t.getId(), t.getTitre(), t.getDescription(), t.getStatut(), t.getEcheance(),
                t.getDateCreation(), t.getProjet().getId(),
                t.getResponsable() != null ? t.getResponsable().getId() : null,
                t.getResponsable() != null ? t.getResponsable().getPrenom() + " " + t.getResponsable().getNom() : null);
    }
}
