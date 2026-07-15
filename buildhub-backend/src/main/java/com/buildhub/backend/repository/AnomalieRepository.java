package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Anomalie;
import com.buildhub.backend.enums.StatutAnomalie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnomalieRepository extends JpaRepository<Anomalie, UUID> {
    List<Anomalie> findByProjetId(UUID projetId);
    List<Anomalie> findByAssigneAId(UUID utilisateurId);
    List<Anomalie> findByProjetIdAndStatut(UUID projetId, StatutAnomalie statut);
}
