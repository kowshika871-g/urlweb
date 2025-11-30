package com.examportal.controller;

import com.examportal.dto.auth.LoginRequest;
import com.examportal.dto.auth.LoginResponse;
import com.examportal.dto.auth.RefreshTokenRequest;
import com.examportal.dto.auth.RegisterRequest;
import com.examportal.entity.User;
import com.examportal.entity.enums.UserRole;
import com.examportal.security.CustomUserDetailsService;
import com.examportal.security.JwtTokenProvider;
import com.examportal.service.EmailService;
import com.examportal.service.PermissionService;
import com.examportal.service.ISessionService;
import com.examportal.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;
    private final ISessionService sessionService;
    private final PermissionService permissionService;
    private final com.examportal.repository.UserRepository userRepository;
    private final EmailService emailService;

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth endpoint is working");
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        log.info("Registration attempt for email: {}", registerRequest.getEmail());
        try {
            // Create the user
            UserRole role = UserRole.valueOf(registerRequest.getRole());
            
            // Split full name into first and last name
            String[] nameParts = registerRequest.getFullName().trim().split("\\s+", 2);
            String firstName = nameParts[0];
            String lastName = nameParts.length > 1 ? nameParts[1] : "";
            
            User user = userService.createUser(
                registerRequest.getEmail(),
                registerRequest.getPassword(),
                firstName,
                lastName,
                role
            );
            
            // Set additional fields
            user.setMobileNumber(registerRequest.getMobileNumber());
            user.setCollegeId(registerRequest.getCollegeId());
            user.setDepartment(registerRequest.getDepartment());
            user.setEmailVerified(false); // Require email verification
            
            // Generate verification token
            String verificationToken = UUID.randomUUID().toString();
            user.setVerificationToken(verificationToken);
            
            // Save user with additional fields
            userRepository.save(user);
            
            // Create default permissions for the role
            permissionService.createDefaultPermissions(user.getId());

            // Send verification email
            emailService.sendVerificationEmail(user.getEmail(), registerRequest.getFullName(), verificationToken);
            
            // Also log for testing
            log.info("Verification token for {}: {}", user.getEmail(), verificationToken);
            log.info("Verification link: http://localhost:3001/verify-email?token={}", verificationToken);

            // Return success message without auto-login
            java.util.Map<String, String> response = new java.util.HashMap<>();
            response.put("message", "Registration successful! Please check your email to verify your account.");
            response.put("email", user.getEmail());

            log.info("User {} registered successfully. Email verification required.", registerRequest.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.error("Registration failed for user: {} - {}", registerRequest.getEmail(), e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Registration failed for user: {}", registerRequest.getEmail(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Registration failed. Please try again."));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login attempt for email: {}", loginRequest.getEmail());
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String jwt = tokenProvider.generateToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(authentication);

            CustomUserDetailsService.CustomUserPrincipal userPrincipal = 
                (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
            User user = userPrincipal.getUser();

            // Check if email is verified
            if (!user.getEmailVerified()) {
                log.warn("Login attempt with unverified email: {}", loginRequest.getEmail());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null); // Will be handled by frontend
            }

            LoginResponse response = LoginResponse.builder()
                .accessToken(jwt)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationTimeInMs() / 1000) // in seconds
                .user(LoginResponse.UserInfo.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole())
                    .build())
                .build();

            log.info("User {} logged in successfully", loginRequest.getEmail());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Login failed for user: {}", loginRequest.getEmail(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        try {
            String refreshToken = refreshRequest.getRefreshToken();

            if (!tokenProvider.validateToken(refreshToken) || !tokenProvider.isRefreshToken(refreshToken)) {
                return ResponseEntity.badRequest().build();
            }

            UUID userId = tokenProvider.getUserIdFromToken(refreshToken);
            User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            if (!user.getIsActive()) {
                return ResponseEntity.badRequest().build();
            }

            // Create new authentication for token generation
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                new CustomUserDetailsService.CustomUserPrincipal(user),
                null,
                new CustomUserDetailsService.CustomUserPrincipal(user).getAuthorities()
            );

            String newJwt = tokenProvider.generateToken(authentication);
            String newRefreshToken = tokenProvider.generateRefreshToken(authentication);

            LoginResponse response = LoginResponse.builder()
                .accessToken(newJwt)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationTimeInMs() / 1000)
                .user(LoginResponse.UserInfo.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole())
                    .build())
                .build();

            log.info("Token refreshed for user: {}", user.getEmail());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Token refresh failed", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        try {
            // Get JWT token from request
            String jwt = getJwtFromRequest(request);
            if (jwt != null) {
                // Add token to blacklist
                Date expiration = tokenProvider.getExpirationDateFromToken(jwt);
                long ttlMs = expiration.getTime() - System.currentTimeMillis();
                if (ttlMs > 0) {
                    sessionService.storeTokenBlacklist(jwt, Duration.ofMillis(ttlMs));
                }
            }

            // Clear security context
            SecurityContextHolder.clearContext();
            log.info("User logged out successfully");
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error during logout", e);
            return ResponseEntity.ok().build(); // Still return success for logout
        }
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse.UserInfo> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        CustomUserDetailsService.CustomUserPrincipal userPrincipal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        User user = userPrincipal.getUser();

        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole())
            .build();

        return ResponseEntity.ok(userInfo);
    }

    private LoginResponse.UserInfo buildUserInfo(User user) {
        return LoginResponse.UserInfo.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole())
            .permissions(permissionService.getUserPermissions(user.getId()).getPermissions())
            .isActive(user.getIsActive())
            .build();
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam("token") String token) {
        log.info("Email verification attempt with token: {}", token);
        
        try {
            User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));
            
            if (user.getEmailVerified()) {
                java.util.Map<String, String> response = new java.util.HashMap<>();
                response.put("message", "Email already verified. You can log in now.");
                return ResponseEntity.ok(response);
            }
            
            // Verify the email
            user.setEmailVerified(true);
            user.setVerificationToken(null); // Clear the token
            userRepository.save(user);
            
            // Send welcome email
            emailService.sendWelcomeEmail(user.getEmail(), user.getFullName());
            
            java.util.Map<String, String> response = new java.util.HashMap<>();
            response.put("message", "Email verified successfully! You can now log in.");
            
            log.info("Email verified successfully for user: {}", user.getEmail());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Email verification failed: {}", e.getMessage());
            java.util.Map<String, String> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            log.error("Email verification failed", e);
            java.util.Map<String, String> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Verification failed. Please try again.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Simple error response class
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class ErrorResponse {
        private String message;
    }
}
