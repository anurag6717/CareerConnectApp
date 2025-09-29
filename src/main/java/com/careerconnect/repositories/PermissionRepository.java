package com.careerconnect.repositories;

import com.careerconnect.entities.Permission;
import com.careerconnect.enums.PermissionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByNameAndIsActiveTrue(PermissionType name);
}