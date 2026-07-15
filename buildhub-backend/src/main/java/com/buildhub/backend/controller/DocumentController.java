package com.buildhub.backend.controller;

import com.buildhub.backend.dto.document.DocumentRequest;
import com.buildhub.backend.dto.document.DocumentResponse;
import com.buildhub.backend.dto.version.VersionResponse;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.DocumentService;
import com.buildhub.backend.service.VersionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final VersionService versionService;

    @PostMapping
    public ResponseEntity<DocumentResponse> creer(@Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.creer(request));
    }

    @GetMapping
    public List<DocumentResponse> listerParProjet(@RequestParam UUID projetId) {
        return documentService.listerParProjet(projetId);
    }

    @GetMapping("/{id}")
    public DocumentResponse obtenir(@PathVariable UUID id) {
        return documentService.obtenir(id);
    }

    @PostMapping(value = "/{id}/versions", consumes = "multipart/form-data")
    public ResponseEntity<VersionResponse> deposerVersion(@PathVariable UUID id,
                                                            @RequestParam("fichier") MultipartFile fichier,
                                                            @RequestParam(value = "commentaire", required = false) String commentaire,
                                                            @AuthenticationPrincipal CustomUserDetails principal) {
        VersionResponse response = versionService.deposer(id, fichier, commentaire, principal.getUtilisateur().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/versions")
    public List<VersionResponse> historiqueVersions(@PathVariable UUID id) {
        return versionService.historique(id);
    }
}
