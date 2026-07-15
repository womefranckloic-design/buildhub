package com.buildhub.backend.service;

import com.buildhub.backend.dto.revision.RevisionRequest;
import com.buildhub.backend.dto.revision.RevisionResponse;
import com.buildhub.backend.entity.Revision;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.entity.Version;
import com.buildhub.backend.enums.StatutRevision;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.RevisionRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implemente le cas d'utilisation "Proposer et valider une revision de plan"
 * (diagramme de sequence DS-01 du rapport de conception) : une revision est
 * PROPOSEE, peut etre commentee, puis APPROUVEE/REJETEE, et enfin FUSIONNEE.
 */
@Service
@RequiredArgsConstructor
public class RevisionService {

    private final RevisionRepository revisionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final VersionService versionService;
    private final NotificationService notificationService;
    private final ProjectAccessService projectAccessService;

    @Transactional
    public RevisionResponse proposer(RevisionRequest request, UUID auteurId) {
        Version versionBase = versionService.getVersionOrThrow(request.versionBaseId());
        Version versionProposee = versionService.getVersionOrThrow(request.versionProposeeId());
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + auteurId));

        if (!versionBase.getDocument().getId().equals(versionProposee.getDocument().getId())) {
            throw new BadRequestException("Les deux versions doivent appartenir au meme document");
        }

        Revision revision = Revision.builder()
                .titre(request.titre())
                .description(request.description())
                .versionBase(versionBase)
                .versionProposee(versionProposee)
                .auteur(auteur)
                .build();
        revision = revisionRepository.save(revision);

        Utilisateur createurProjet = versionBase.getDocument().getProjet().getCreateur();
        if (!createurProjet.getId().equals(auteur.getId())) {
            notificationService.notifier(createurProjet,
                    "Nouvelle revision proposee par " + auteur.getPrenom() + " " + auteur.getNom()
                            + " sur le document \"" + versionBase.getDocument().getNom() + "\"");
        }

        return toResponse(revision);
    }

    @Transactional
    public RevisionResponse approuver(UUID revisionId, UUID validateurId, String motif) {
        Revision revision = getRevisionOrThrow(revisionId);
        projectAccessService.exiger(getProjetId(revision), validateurId,
                RoleType.INGENIEUR_CHEF_PROJET, RoleType.CONTROLEUR_TECHNIQUE);
        exigerStatut(revision, StatutRevision.PROPOSEE, StatutRevision.EN_REVUE);

        Utilisateur validateur = utilisateurRepository.findById(validateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + validateurId));

        revision.setStatut(StatutRevision.APPROUVEE);
        revision.setDateDecision(LocalDateTime.now());
        revision.setMotifDecision(motif);
        revision.setValidePar(validateur);
        revision = revisionRepository.save(revision);

        return fusionner(revision.getId());
    }

    @Transactional
    public RevisionResponse rejeter(UUID revisionId, UUID validateurId, String motif) {
        Revision revision = getRevisionOrThrow(revisionId);
        projectAccessService.exiger(getProjetId(revision), validateurId,
                RoleType.INGENIEUR_CHEF_PROJET, RoleType.CONTROLEUR_TECHNIQUE);
        exigerStatut(revision, StatutRevision.PROPOSEE, StatutRevision.EN_REVUE);

        Utilisateur validateur = utilisateurRepository.findById(validateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + validateurId));

        revision.setStatut(StatutRevision.REJETEE);
        revision.setDateDecision(LocalDateTime.now());
        revision.setMotifDecision(motif);
        revision.setValidePar(validateur);
        revision = revisionRepository.save(revision);

        notificationService.notifier(revision.getAuteur(),
                "Votre revision \"" + revision.getTitre() + "\" a ete rejetee" +
                        (motif != null && !motif.isBlank() ? " : " + motif : ""));

        return toResponse(revision);
    }

    @Transactional
    public RevisionResponse fusionner(UUID revisionId) {
        Revision revision = getRevisionOrThrow(revisionId);
        if (revision.getStatut() != StatutRevision.APPROUVEE) {
            throw new BadRequestException("Seule une revision APPROUVEE peut etre fusionnee");
        }
        revision.setStatut(StatutRevision.FUSIONNEE);
        revision = revisionRepository.save(revision);

        notificationService.notifier(revision.getAuteur(),
                "Votre revision \"" + revision.getTitre() + "\" a ete approuvee et fusionnee");

        return toResponse(revision);
    }

    @Transactional(readOnly = true)
    public List<RevisionResponse> listerParDocument(UUID documentId) {
        return revisionRepository.findByVersionBaseDocumentId(documentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RevisionResponse obtenir(UUID id) {
        return toResponse(getRevisionOrThrow(id));
    }

    private Revision getRevisionOrThrow(UUID id) {
        return revisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Revision introuvable : " + id));
    }

    private UUID getProjetId(Revision revision) {
        return revision.getVersionBase().getDocument().getProjet().getId();
    }

    private void exigerStatut(Revision revision, StatutRevision... statutsAutorises) {
        for (StatutRevision s : statutsAutorises) {
            if (revision.getStatut() == s) return;
        }
        throw new BadRequestException("Cette revision ne peut pas etre traitee depuis le statut " + revision.getStatut());
    }

    private RevisionResponse toResponse(Revision r) {
        return new RevisionResponse(
                r.getId(), r.getTitre(), r.getDescription(), r.getStatut(), r.getDateCreation(),
                r.getDateDecision(), r.getMotifDecision(),
                r.getVersionBase().getId(), r.getVersionBase().getNumero(),
                r.getVersionProposee().getId(), r.getVersionProposee().getNumero(),
                r.getAuteur().getId(), r.getAuteur().getPrenom() + " " + r.getAuteur().getNom(),
                r.getValidePar() != null ? r.getValidePar().getId() : null,
                r.getValidePar() != null ? r.getValidePar().getPrenom() + " " + r.getValidePar().getNom() : null
        );
    }
}
