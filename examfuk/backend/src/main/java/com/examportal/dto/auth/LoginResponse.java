package com.examportal.dto.auth;

import com.examportal.entity.enums.Permission;
import com.examportal.entity.enums.UserRole;
import lombok.Builder;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class LoginResponse {
    
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn; // in seconds
    private UserInfo user;
    
    @Data
    @Builder
    public static class UserInfo {
        private UUID id;
        private String email;
        private String firstName;
        private String lastName;
        private UserRole role;
        private Boolean isActive;
        private Set<Permission> permissions;
    }
}