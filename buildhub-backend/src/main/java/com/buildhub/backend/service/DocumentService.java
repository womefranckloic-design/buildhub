package com.buildhub.backend.service;

import com.buildhub.backend.dto.document.DocumentRequest;
import com.buildhub.backend.dto.document.DocumentResponse;
import com.buildhub.backend.entity.Document;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.DocumentRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.VersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjetRepository projetRepository;
    private final VersionRepository versionRepository;

    @Transactional
    public DocumentResponse creer(DocumentRequest request) {
        Projet projet = projetRepository.findById(request.projetId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + request.projetId()));

        Document document = Document.builder()
                .nom(request.nom())
                .typeFichier(request.typeFichier())
                .projet(projet)
                .build();
        document = documentRepository.save(document);
        return toResponse(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listerParProjet(UUID projetId) {
        return documentRepository.findByProjetId(projetId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse obtenir(UUID id) {
        return toResponse(getDocumentOrThrow(id));
    }

    Document getDocumentOrThrow(UUID id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document introuvable : " + id));
    }

    private DocumentResponse toResponse(Document d) {
        int nbVersions = versionRepository.findByDocumentIdOrderByNumeroDesc(d.getId()).size();
        return new DocumentResponse(d.getId(), d.getNom(), d.getTypeFichier(), d.getProjet().getId(),
                d.getDateCreation(), nbVersions);
    }
}
