package com.examportal.security;

import com.examportal.entity.User;
import com.examportal.entity.enums.UserRole;
import com.examportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service("authService")
@RequiredArgsConstructor
public class AuthorizationService {

    private final UserService userService;

    public boolean isOwner(UUID userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        return principal.getUser().getId().equals(userId);
    }

    public boolean isRecruiterOrAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        UserRole role = principal.getUser().getRole();
        return role == UserRole.RECRUITER || role == UserRole.ADMIN;
    }

    public boolean isCandidateOrAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        UserRole role = principal.getUser().getRole();
        return role == UserRole.CANDIDATE || role == UserRole.ADMIN;
    }

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        return principal.getUser().getRole() == UserRole.ADMIN;
    }

    public boolean canAccessExam(UUID examId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        
        // Admin can access any exam
        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }
        
        // Recruiters can access exams they created
        if (user.getRole() == UserRole.RECRUITER) {
            // This would need to be implemented with exam service
            return true; // Simplified for now
        }
        
        // Candidates can access exams assigned to them
        if (user.getRole() == UserRole.CANDIDATE) {
            // This would need to be implemented with assignment service
            return true; // Simplified for now
        }
        
        return false;
    }

    public boolean canAccessUser(UUID userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        
        // Admin can access any user
        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }
        
        // Users can access their own data
        return user.getId().equals(userId);
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        CustomUserDetailsService.CustomUserPrincipal principal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        return principal.getUser();
    }

    public UUID getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    public UserRole getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }
}