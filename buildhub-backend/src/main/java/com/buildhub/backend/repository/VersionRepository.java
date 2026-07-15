package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Version;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VersionRepository extends JpaRepository<Version, UUID> {
    List<Version> findByDocumentIdOrderByNumeroDesc(UUID documentId);
    Optional<Version> findTopByDocumentIdOrderByNumeroDesc(UUID documentId);
}
