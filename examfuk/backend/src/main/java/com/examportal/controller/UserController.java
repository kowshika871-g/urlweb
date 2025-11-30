package com.examportal.controller;

import com.examportal.dto.auth.LoginResponse;
import com.examportal.entity.User;
import com.examportal.entity.enums.Permission;
import com.examportal.entity.enums.UserRole;
import com.examportal.security.AuthorizationService;
import com.examportal.service.PermissionService;
import com.examportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthorizationService authorizationService;
    private final PermissionService permissionService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<LoginResponse.UserInfo>> getAllUsers(Pageable pageable) {
        Page<User> users = userService.findAllUsers(pageable);
        Page<LoginResponse.UserInfo> userInfos = users.map(this::convertToUserInfo);
        return ResponseEntity.ok(userInfos);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("@authService.canAccessUser(#userId)")
    public ResponseEntity<LoginResponse.UserInfo> getUser(@PathVariable UUID userId) {
        User user = userService.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RECRUITER')")
    public ResponseEntity<List<LoginResponse.UserInfo>> getUsersByRole(@PathVariable UserRole role) {
        List<User> users = userService.findActiveUsersByRole(role);
        List<LoginResponse.UserInfo> userInfos = users.stream()
            .map(this::convertToUserInfo)
            .toList();
        return ResponseEntity.ok(userInfos);
    }

    @PutMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> activateUser(@PathVariable UUID userId) {
        User user = userService.activateUser(userId);
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @PutMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> deactivateUser(@PathVariable UUID userId) {
        User user = userService.deactivateUser(userId);
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> changeUserRole(
            @PathVariable UUID userId,
            @RequestBody RoleChangeRequest request) {
        User user = userService.changeUserRole(userId, request.getRole());
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse.UserInfo> getCurrentUser() {
        User user = authorizationService.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserStats> getUserStats() {
        UserStats stats = UserStats.builder()
            .totalUsers(userService.getUserCount())
            .activeUsers(userService.getActiveUserCount())
            .recruiters(userService.getUserCountByRole(UserRole.RECRUITER))
            .candidates(userService.getUserCountByRole(UserRole.CANDIDATE))
            .admins(userService.getUserCountByRole(UserRole.ADMIN))
            .build();
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{userId}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Set<Permission>> getUserPermissions(@PathVariable UUID userId) {
        return ResponseEntity.ok(permissionService.getUserPermissions(userId).getPermissions());
    }

    @PutMapping("/{userId}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> updateUserPermissions(
            @PathVariable UUID userId,
            @RequestBody PermissionsUpdateRequest request) {
        permissionService.updatePermissions(userId, request.getPermissions());
        User user = userService.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @PostMapping("/{userId}/permissions/{permission}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> addPermission(
            @PathVariable UUID userId,
            @PathVariable Permission permission) {
        permissionService.addPermission(userId, permission);
        User user = userService.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    @DeleteMapping("/{userId}/permissions/{permission}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoginResponse.UserInfo> removePermission(
            @PathVariable UUID userId,
            @PathVariable Permission permission) {
        permissionService.removePermission(userId, permission);
        User user = userService.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(convertToUserInfo(user));
    }

    private LoginResponse.UserInfo convertToUserInfo(User user) {
        return LoginResponse.UserInfo.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole())
            .isActive(user.getIsActive())
            .permissions(permissionService.getUserPermissions(user.getId()).getPermissions())
            .build();
    }

    @lombok.Data
    @lombok.Builder
    public static class UserStats {
        private long totalUsers;
        private long activeUsers;
        private long recruiters;
        private long candidates;
        private long admins;
    }

    @lombok.Data
    public static class RoleChangeRequest {
        private UserRole role;
    }

    @lombok.Data
    public static class PermissionsUpdateRequest {
        private Set<Permission> permissions;
    }
}