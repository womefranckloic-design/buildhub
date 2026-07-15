package com.buildhub.backend.repository;

import com.buildhub.backend.entity.MembreProjet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembreProjetRepository extends JpaRepository<MembreProjet, UUID> {
    List<MembreProjet> findByProjetId(UUID projetId);
    List<MembreProjet> findByUtilisateurId(UUID utilisateurId);
    Optional<MembreProjet> findByUtilisateurIdAndProjetId(UUID utilisateurId, UUID projetId);
    boolean existsByUtilisateurIdAndProjetId(UUID utilisateurId, UUID projetId);
}
