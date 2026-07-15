package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CommentaireRepository extends JpaRepository<Commentaire, UUID> {
    List<Commentaire> findByRevisionIdOrderByDateCreationAsc(UUID revisionId);
}
