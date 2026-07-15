package com.buildhub.backend.controller;

import com.buildhub.backend.dto.tache.TacheRequest;
import com.buildhub.backend.dto.tache.TacheResponse;
import com.buildhub.backend.dto.tache.TacheStatutRequest;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.TacheService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taches")
@RequiredArgsConstructor
public class TacheController {

    private final TacheService tacheService;

    @PostMapping
    public ResponseEntity<TacheResponse> creer(@Valid @RequestBody TacheRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tacheService.creer(request));
    }

    @GetMapping
    public List<TacheResponse> listerParProjet(@RequestParam UUID projetId) {
        return tacheService.listerParProjet(projetId);
    }

    @GetMapping("/mes-taches")
    public List<TacheResponse> mesTaches(@AuthenticationPrincipal CustomUserDetails principal) {
        return tacheService.listerParResponsable(principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/statut")
    public TacheResponse changerStatut(@PathVariable UUID id, @Valid @RequestBody TacheStatutRequest request) {
        return tacheService.changerStatut(id, request.statut());
    }
}
