package com.buildhub.backend.controller;

import com.buildhub.backend.dto.anomalie.AnomalieRequest;
import com.buildhub.backend.dto.anomalie.AnomalieResponse;
import com.buildhub.backend.dto.anomalie.AssignationRequest;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.AnomalieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/anomalies")
@RequiredArgsConstructor
public class AnomalieController {

    private final AnomalieService anomalieService;

    @PostMapping
    public ResponseEntity<AnomalieResponse> signaler(@Valid @RequestBody AnomalieRequest request,
                                                       @AuthenticationPrincipal CustomUserDetails principal) {
        AnomalieResponse response = anomalieService.signaler(request, principal.getUtilisateur().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public AnomalieResponse obtenir(@PathVariable UUID id) {
        return anomalieService.obtenir(id);
    }

    @GetMapping
    public List<AnomalieResponse> listerParProjet(@RequestParam UUID projetId) {
        return anomalieService.listerParProjet(projetId);
    }

    @GetMapping("/assignees-a-moi")
    public List<AnomalieResponse> mesAnomaliesAssignees(@AuthenticationPrincipal CustomUserDetails principal) {
        return anomalieService.listerAssigneesA(principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/assigner")
    public AnomalieResponse assigner(@PathVariable UUID id, @Valid @RequestBody AssignationRequest request,
                                      @AuthenticationPrincipal CustomUserDetails principal) {
        return anomalieService.assigner(id, request.assigneAId(), principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/demarrer")
    public AnomalieResponse demarrer(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails principal) {
        return anomalieService.demarrer(id, principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/cloturer")
    public AnomalieResponse cloturer(@PathVariable UUID id, @AuthenticationPrincipal CustomUserDetails principal) {
        return anomalieService.cloturer(id, principal.getUtilisateur().getId());
    }
}
