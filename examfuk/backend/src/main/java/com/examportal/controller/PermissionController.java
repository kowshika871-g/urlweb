package com.examportal.controller;

import com.examportal.entity.UserPermissions;
import com.examportal.entity.enums.Permission;
import com.examportal.service.PermissionService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserPermissions> getUserPermissions(@PathVariable UUID userId) {
        return ResponseEntity.ok(permissionService.getUserPermissions(userId));
    }

    @PutMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserPermissions> updatePermissions(
            @PathVariable UUID userId,
            @RequestBody PermissionUpdateRequest request) {
        return ResponseEntity.ok(permissionService.updatePermissions(userId, request.getPermissions()));
    }

    @PostMapping("/user/{userId}/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserPermissions> addPermission(
            @PathVariable UUID userId,
            @RequestBody PermissionRequest request) {
        return ResponseEntity.ok(permissionService.addPermission(userId, request.getPermission()));
    }

    @PostMapping("/user/{userId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserPermissions> removePermission(
            @PathVariable UUID userId,
            @RequestBody PermissionRequest request) {
        return ResponseEntity.ok(permissionService.removePermission(userId, request.getPermission()));
    }

    @PostMapping("/user/{userId}/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetToDefault(@PathVariable UUID userId) {
        permissionService.resetToDefaultPermissions(userId);
        return ResponseEntity.ok().build();
    }

    @Data
    public static class PermissionUpdateRequest {
        private Set<Permission> permissions;
    }

    @Data
    public static class PermissionRequest {
        private Permission permission;
    }
}
