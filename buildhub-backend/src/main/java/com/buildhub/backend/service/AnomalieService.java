package com.buildhub.backend.service;

import com.buildhub.backend.dto.anomalie.AnomalieRequest;
import com.buildhub.backend.dto.anomalie.AnomalieResponse;
import com.buildhub.backend.entity.Anomalie;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.enums.Priorite;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.enums.StatutAnomalie;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.AnomalieRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implemente le cas d'utilisation "Signaler et resoudre une anomalie de chantier"
 * (diagramme de sequence DS-02 du rapport de conception), module SiteTrack.
 */
@Service
@RequiredArgsConstructor
public class AnomalieService {

    private final AnomalieRepository anomalieRepository;
    private final ProjetRepository projetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final ProjectAccessService projectAccessService;

    @Transactional
    public AnomalieResponse signaler(AnomalieRequest request, UUID signaleParId) {
        Projet projet = projetRepository.findById(request.projetId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + request.projetId()));
        Utilisateur signaleur = utilisateurRepository.findById(signaleParId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + signaleParId));

        Anomalie anomalie = Anomalie.builder()
                .titre(request.titre())
                .description(request.description())
                .priorite(request.priorite() != null ? request.priorite() : Priorite.MOYENNE)
                .positionX(request.positionX())
                .positionY(request.positionY())
                .photoUrl(request.photoUrl())
                .projet(projet)
                .signalePar(signaleur)
                .build();
        anomalie = anomalieRepository.save(anomalie);

        notificationService.notifier(projet.getCreateur(),
                "Nouvelle anomalie signalee sur \"" + projet.getNom() + "\" par " + signaleur.getPrenom() + " " + signaleur.getNom());

        return toResponse(anomalie);
    }

    @Transactional
    public AnomalieResponse assigner(UUID anomalieId, UUID assigneAId, UUID demandeurId) {
        Anomalie anomalie = getAnomalieOrThrow(anomalieId);
        projectAccessService.exiger(anomalie.getProjet().getId(), demandeurId, RoleType.INGENIEUR_CHEF_PROJET);
        Utilisateur assigne = utilisateurRepository.findById(assigneAId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + assigneAId));

        anomalie.setAssigneA(assigne);
        anomalie.setStatut(StatutAnomalie.ASSIGNEE);
        anomalie = anomalieRepository.save(anomalie);

        notificationService.notifier(assigne,
                "Une anomalie vous a ete assignee : \"" + anomalie.getTitre() + "\"");

        return toResponse(anomalie);
    }

    @Transactional
    public AnomalieResponse demarrer(UUID anomalieId, UUID demandeurId) {
        Anomalie anomalie = getAnomalieOrThrow(anomalieId);
        projectAccessService.exiger(anomalie.getProjet().getId(), demandeurId,
                RoleType.INGENIEUR_CHEF_PROJET, RoleType.CHEF_CHANTIER);
        anomalie.setStatut(StatutAnomalie.EN_COURS);
        return toResponse(anomalieRepository.save(anomalie));
    }

    @Transactional
    public AnomalieResponse cloturer(UUID anomalieId, UUID demandeurId) {
        Anomalie anomalie = getAnomalieOrThrow(anomalieId);
        projectAccessService.exiger(anomalie.getProjet().getId(), demandeurId,
                RoleType.INGENIEUR_CHEF_PROJET, RoleType.CHEF_CHANTIER);
        if (anomalie.getStatut() == StatutAnomalie.CLOTUREE) {
            throw new BadRequestException("Cette anomalie est deja cloturee");
        }
        anomalie.setStatut(StatutAnomalie.CLOTUREE);
        anomalie.setDateCloture(LocalDateTime.now());
        anomalie = anomalieRepository.save(anomalie);

        notificationService.notifier(anomalie.getSignalePar(),
                "L'anomalie \"" + anomalie.getTitre() + "\" a ete cloturee");

        return toResponse(anomalie);
    }

    @Transactional(readOnly = true)
    public List<AnomalieResponse> listerParProjet(UUID projetId) {
        return anomalieRepository.findByProjetId(projetId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AnomalieResponse> listerAssigneesA(UUID utilisateurId) {
        return anomalieRepository.findByAssigneAId(utilisateurId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AnomalieResponse obtenir(UUID id) {
        return toResponse(getAnomalieOrThrow(id));
    }

    private Anomalie getAnomalieOrThrow(UUID id) {
        return anomalieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anomalie introuvable : " + id));
    }

    private AnomalieResponse toResponse(Anomalie a) {
        return new AnomalieResponse(a.getId(), a.getTitre(), a.getDescription(), a.getStatut(), a.getPriorite(),
                a.getDateSignalement(), a.getDateCloture(), a.getPositionX(), a.getPositionY(), a.getPhotoUrl(),
                a.getProjet().getId(), a.getSignalePar().getId(), a.getSignalePar().getPrenom() + " " + a.getSignalePar().getNom(),
                a.getAssigneA() != null ? a.getAssigneA().getId() : null,
                a.getAssigneA() != null ? a.getAssigneA().getPrenom() + " " + a.getAssigneA().getNom() : null);
    }
}
