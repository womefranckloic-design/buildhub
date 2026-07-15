package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Utilisateur;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("""
            SELECT u FROM Utilisateur u
            WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(u.nom) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(u.prenom) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY u.nom, u.prenom
            """)
    List<Utilisateur> rechercher(@Param("q") String q, Pageable pageable);
}
