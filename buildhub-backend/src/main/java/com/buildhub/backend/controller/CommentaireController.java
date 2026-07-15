package com.buildhub.backend.controller;

import com.buildhub.backend.dto.commentaire.CommentaireRequest;
import com.buildhub.backend.dto.commentaire.CommentaireResponse;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.CommentaireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/commentaires")
@RequiredArgsConstructor
public class CommentaireController {

    private final CommentaireService commentaireService;

    @PostMapping
    public ResponseEntity<CommentaireResponse> ajouter(@Valid @RequestBody CommentaireRequest request,
                                                         @AuthenticationPrincipal CustomUserDetails principal) {
        CommentaireResponse response = commentaireService.ajouter(request, principal.getUtilisateur().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<CommentaireResponse> listerParRevision(@RequestParam UUID revisionId) {
        return commentaireService.listerParRevision(revisionId);
    }
}
