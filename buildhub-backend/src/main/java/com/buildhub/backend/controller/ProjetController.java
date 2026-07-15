package com.buildhub.backend.controller;

import com.buildhub.backend.dto.membre.MembreProjetRequest;
import com.buildhub.backend.dto.membre.MembreProjetResponse;
import com.buildhub.backend.dto.projet.ProjetRequest;
import com.buildhub.backend.dto.projet.ProjetResponse;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.ProjetRapportService;
import com.buildhub.backend.service.ProjetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService projetService;
    private final ProjetRapportService projetRapportService;

    @PostMapping
    public ResponseEntity<ProjetResponse> creer(@Valid @RequestBody ProjetRequest request,
                                                 @AuthenticationPrincipal CustomUserDetails principal) {
        ProjetResponse response = projetService.creer(request, principal.getUtilisateur().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<ProjetResponse> listerMesProjets(@AuthenticationPrincipal CustomUserDetails principal) {
        return projetService.listerParUtilisateur(principal.getUtilisateur().getId());
    }

    @GetMapping("/{id}")
    public ProjetResponse obtenir(@PathVariable UUID id) {
        return projetService.obtenir(id);
    }

    @PutMapping("/{id}")
    public ProjetResponse mettreAJour(@PathVariable UUID id, @Valid @RequestBody ProjetRequest request,
                                       @AuthenticationPrincipal CustomUserDetails principal) {
        return projetService.mettreAJour(id, request, principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/archiver")
    public ProjetResponse archiver(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails principal) {
        return projetService.archiver(id, principal.getUtilisateur().getId());
    }

    @PostMapping("/{id}/membres")
    public ResponseEntity<MembreProjetResponse> ajouterMembre(@PathVariable UUID id,
                                                                @Valid @RequestBody MembreProjetRequest request,
                                                                @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projetService.ajouterMembre(id, request, principal.getUtilisateur().getId()));
    }

    @GetMapping("/{id}/membres")
    public List<MembreProjetResponse> listerMembres(@PathVariable UUID id) {
        return projetService.listerMembres(id);
    }

    @GetMapping("/{id}/rapport")
    public ResponseEntity<byte[]> telechargerRapport(@PathVariable UUID id) {
        byte[] pdf = projetRapportService.genererRapport(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("rapport-projet.pdf")
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }
}
