package com.buildhub.backend.service;

import com.buildhub.backend.dto.commentaire.CommentaireRequest;
import com.buildhub.backend.dto.commentaire.CommentaireResponse;
import com.buildhub.backend.entity.Commentaire;
import com.buildhub.backend.entity.Revision;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.CommentaireRepository;
import com.buildhub.backend.repository.RevisionRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentaireService {

    private final CommentaireRepository commentaireRepository;
    private final RevisionRepository revisionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;

    @Transactional
    public CommentaireResponse ajouter(CommentaireRequest request, UUID auteurId) {
        Revision revision = revisionRepository.findById(request.revisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Revision introuvable : " + request.revisionId()));
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + auteurId));

        Commentaire commentaire = Commentaire.builder()
                .contenu(request.contenu())
                .revision(revision)
                .auteur(auteur)
                .positionX(request.positionX())
                .positionY(request.positionY())
                .build();
        commentaire = commentaireRepository.save(commentaire);

        if (!revision.getAuteur().getId().equals(auteur.getId())) {
            notificationService.notifier(revision.getAuteur(),
                    auteur.getPrenom() + " " + auteur.getNom() + " a commente votre revision \"" + revision.getTitre() + "\"");
        }

        return toResponse(commentaire);
    }

    @Transactional(readOnly = true)
    public List<CommentaireResponse> listerParRevision(UUID revisionId) {
        return commentaireRepository.findByRevisionIdOrderByDateCreationAsc(revisionId).stream().map(this::toResponse).toList();
    }

    private CommentaireResponse toResponse(Commentaire c) {
        return new CommentaireResponse(c.getId(), c.getContenu(), c.getDateCreation(), c.getPositionX(), c.getPositionY(),
                c.getRevision().getId(), c.getAuteur().getId(), c.getAuteur().getPrenom() + " " + c.getAuteur().getNom());
    }
}
