package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProjetRepository extends JpaRepository<Projet, UUID> {
    List<Projet> findByCreateurId(UUID createurId);
}
