package com.buildhub.backend.repository;

import com.buildhub.backend.entity.Role;
import com.buildhub.backend.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByLibelle(RoleType libelle);
}
