package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Revision;
import com.buildhub.backend.enums.StatutRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RevisionRepository extends JpaRepository<Revision, UUID> {
    List<Revision> findByVersionBaseDocumentId(UUID documentId);
    List<Revision> findByVersionBaseDocumentProjetId(UUID projetId);
    List<Revision> findByStatut(StatutRevision statut);
    List<Revision> findByAuteurId(UUID auteurId);
}
