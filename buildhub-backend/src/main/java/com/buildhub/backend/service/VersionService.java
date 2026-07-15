package com.buildhub.backend.service;

import com.buildhub.backend.dto.version.VersionResponse;
import com.buildhub.backend.entity.Document;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.entity.Version;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.UtilisateurRepository;
import com.buildhub.backend.repository.VersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VersionService {

    private final VersionRepository versionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final DocumentService documentService;
    private final StorageService storageService;

    @Transactional
    public VersionResponse deposer(UUID documentId, MultipartFile fichier, String commentaire, UUID auteurId) {
        Document document = documentService.getDocumentOrThrow(documentId);
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + auteurId));

        StorageService.StoredFile stored = storageService.store(fichier, documentId.toString());

        int prochainNumero = versionRepository.findTopByDocumentIdOrderByNumeroDesc(documentId)
                .map(v -> v.getNumero() + 1).orElse(1);

        Version version = Version.builder()
                .document(document)
                .numero(prochainNumero)
                .hash(stored.hash())
                .cheminStockage(stored.cheminStockage())
                .tailleOctets(stored.tailleOctets())
                .commentaire(commentaire)
                .auteur(auteur)
                .build();

        return toResponse(versionRepository.save(version));
    }

    @Transactional(readOnly = true)
    public List<VersionResponse> historique(UUID documentId) {
        return versionRepository.findByDocumentIdOrderByNumeroDesc(documentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VersionResponse obtenir(UUID id) {
        return toResponse(getVersionOrThrow(id));
    }

    Version getVersionOrThrow(UUID id) {
        return versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Version introuvable : " + id));
    }

    public record Telechargement(InputStream flux, String nomFichier, String typeContenu) {}

    @Transactional(readOnly = true)
    public Telechargement telecharger(UUID versionId) {
        Version version = getVersionOrThrow(versionId);
        InputStream flux = storageService.load(version.getCheminStockage());
        String chemin = version.getCheminStockage();
        String nomFichier = chemin.contains("_")
                ? chemin.substring(chemin.lastIndexOf('/') + 1)
                : "version-" + version.getNumero();
        String typeContenu = switch (version.getDocument().getTypeFichier()) {
            case PDF -> "application/pdf";
            case DWG -> "application/acad";
            case DXF -> "application/dxf";
            case IFC -> "application/x-step";
            case RVT -> "application/octet-stream";
            case AUTRE -> "application/octet-stream";
        };
        return new Telechargement(flux, nomFichier, typeContenu);
    }

    /**
     * Comparaison simplifiee de deux versions (diff) : dans cette premiere iteration,
     * la comparaison se limite aux metadonnees (hash, taille, auteur, date).
     * L'affichage d'un diff visuel des plans (CAO/BIM) sera assure cote frontend
     * a partir de ces metadonnees et des fichiers telechargeables.
     */
    public record DiffResult(VersionResponse base, VersionResponse proposee, boolean identiques) {}

    @Transactional(readOnly = true)
    public DiffResult comparer(UUID versionBaseId, UUID versionProposeeId) {
        Version base = getVersionOrThrow(versionBaseId);
        Version proposee = getVersionOrThrow(versionProposeeId);
        boolean identiques = base.getHash().equals(proposee.getHash());
        return new DiffResult(toResponse(base), toResponse(proposee), identiques);
    }

    private VersionResponse toResponse(Version v) {
        return new VersionResponse(v.getId(), v.getNumero(), v.getDateDepot(), v.getHash(), v.getCommentaire(),
                v.getCheminStockage(), v.getTailleOctets(), v.getDocument().getId(), v.getAuteur().getId(),
                v.getAuteur().getPrenom() + " " + v.getAuteur().getNom());
    }
}
