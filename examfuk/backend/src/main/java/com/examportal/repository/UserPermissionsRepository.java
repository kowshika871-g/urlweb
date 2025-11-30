package com.examportal.repository;

import com.examportal.entity.UserPermissions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserPermissionsRepository extends JpaRepository<UserPermissions, UUID> {
    Optional<UserPermissions> findByUserId(UUID userId);
    void deleteByUserId(UUID userId);
}
