package com.buildhub.backend.controller;

import com.buildhub.backend.dto.revision.RevisionDecisionRequest;
import com.buildhub.backend.dto.revision.RevisionRequest;
import com.buildhub.backend.dto.revision.RevisionResponse;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.RevisionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/revisions")
@RequiredArgsConstructor
public class RevisionController {

    private final RevisionService revisionService;

    @PostMapping
    public ResponseEntity<RevisionResponse> proposer(@Valid @RequestBody RevisionRequest request,
                                                       @AuthenticationPrincipal CustomUserDetails principal) {
        RevisionResponse response = revisionService.proposer(request, principal.getUtilisateur().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public RevisionResponse obtenir(@PathVariable UUID id) {
        return revisionService.obtenir(id);
    }

    @GetMapping
    public List<RevisionResponse> listerParDocument(@RequestParam UUID documentId) {
        return revisionService.listerParDocument(documentId);
    }

    @PatchMapping("/{id}/approuver")
    public RevisionResponse approuver(@PathVariable UUID id, @RequestBody(required = false) RevisionDecisionRequest request,
                                       @AuthenticationPrincipal CustomUserDetails principal) {
        String motif = request != null ? request.motif() : null;
        return revisionService.approuver(id, principal.getUtilisateur().getId(), motif);
    }

    @PatchMapping("/{id}/rejeter")
    public RevisionResponse rejeter(@PathVariable UUID id, @RequestBody(required = false) RevisionDecisionRequest request,
                                     @AuthenticationPrincipal CustomUserDetails principal) {
        String motif = request != null ? request.motif() : null;
        return revisionService.rejeter(id, principal.getUtilisateur().getId(), motif);
    }
}
