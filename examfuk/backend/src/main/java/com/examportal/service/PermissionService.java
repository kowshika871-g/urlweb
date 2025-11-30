package com.examportal.service;

import com.examportal.entity.User;
import com.examportal.entity.UserPermissions;
import com.examportal.entity.enums.Permission;
import com.examportal.entity.enums.UserRole;
import com.examportal.repository.UserPermissionsRepository;
import com.examportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PermissionService {

    private final UserPermissionsRepository userPermissionsRepository;
    private final UserRepository userRepository;

    public UserPermissions getUserPermissions(UUID userId) {
        return userPermissionsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultPermissions(userId));
    }

    public UserPermissions createDefaultPermissions(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Set<Permission> defaultPermissions = getDefaultPermissionsForRole(user.getRole());
        
        UserPermissions userPermissions = UserPermissions.builder()
                .user(user)
                .permissions(defaultPermissions)
                .build();

        return userPermissionsRepository.save(userPermissions);
    }

    public Set<Permission> getDefaultPermissionsForRole(UserRole role) {
        Set<Permission> permissions = new HashSet<>();
        
        switch (role) {
            case CANDIDATE:
                permissions.add(Permission.TAKE_EXAMS);
                permissions.add(Permission.VIEW_OWN_RESULTS);
                permissions.add(Permission.VIEW_ASSIGNMENTS);
                break;
                
            case RECRUITER:
                permissions.add(Permission.CREATE_QUESTIONS);
                permissions.add(Permission.EDIT_QUESTIONS);
                permissions.add(Permission.DELETE_QUESTIONS);
                permissions.add(Permission.VIEW_QUESTIONS);
                permissions.add(Permission.CREATE_EXAMS);
                permissions.add(Permission.EDIT_EXAMS);
                permissions.add(Permission.DELETE_EXAMS);
                permissions.add(Permission.VIEW_ALL_EXAMS);
                permissions.add(Permission.ASSIGN_EXAMS);
                permissions.add(Permission.VIEW_ASSIGNMENTS);
                permissions.add(Permission.VIEW_ALL_RESULTS);
                permissions.add(Permission.VIEW_STATISTICS);
                break;
                
            case ADMIN:
                // Admins get all permissions
                permissions.addAll(Set.of(Permission.values()));
                break;
        }
        
        return permissions;
    }

    public UserPermissions updatePermissions(UUID userId, Set<Permission> permissions) {
        UserPermissions userPermissions = getUserPermissions(userId);
        userPermissions.setPermissions(permissions);
        UserPermissions updated = userPermissionsRepository.save(userPermissions);
        log.info("Updated permissions for user {}", userId);
        return updated;
    }

    public UserPermissions addPermission(UUID userId, Permission permission) {
        UserPermissions userPermissions = getUserPermissions(userId);
        userPermissions.addPermission(permission);
        UserPermissions updated = userPermissionsRepository.save(userPermissions);
        log.info("Added permission {} to user {}", permission, userId);
        return updated;
    }

    public UserPermissions removePermission(UUID userId, Permission permission) {
        UserPermissions userPermissions = getUserPermissions(userId);
        userPermissions.removePermission(permission);
        UserPermissions updated = userPermissionsRepository.save(userPermissions);
        log.info("Removed permission {} from user {}", permission, userId);
        return updated;
    }

    public boolean hasPermission(UUID userId, Permission permission) {
        UserPermissions userPermissions = getUserPermissions(userId);
        return userPermissions.hasPermission(permission);
    }

    public void resetToDefaultPermissions(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        Set<Permission> defaultPermissions = getDefaultPermissionsForRole(user.getRole());
        updatePermissions(userId, defaultPermissions);
        log.info("Reset permissions to default for user {}", userId);
    }
}
