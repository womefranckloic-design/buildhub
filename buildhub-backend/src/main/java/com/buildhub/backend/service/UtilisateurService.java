package com.buildhub.backend.service;

import com.buildhub.backend.dto.auth.UtilisateurResponse;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> rechercher(String q) {
        if (q == null || q.isBlank() || q.trim().length() < 2) {
            return List.of();
        }
        return utilisateurRepository.rechercher(q.trim(), PageRequest.of(0, 10))
                .stream().map(this::toResponse).toList();
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getTelephone(), u.getRole().getLibelle(), u.getStatut());
    }
}
