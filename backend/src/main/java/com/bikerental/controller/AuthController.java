package com.bikerental.controller;

import com.bikerental.model.User;
import com.bikerental.security.CustomUserDetailsService.UserPrincipal;
import com.bikerental.security.jwt.JwtUtils;
import com.bikerental.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for authentication endpoints.
 * Handles user registration, login, and JWT token management.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * User registration endpoint
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            User user = userService.registerUser(
                signUpRequest.getEmail(),
                signUpRequest.getPhone(),
                signUpRequest.getPassword(),
                signUpRequest.getFirstName(),
                signUpRequest.getLastName()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully!");
            response.put("userId", user.getId());
            response.put("email", user.getEmail());
            response.put("verificationStatus", user.getVerificationStatus());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Registration error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * User login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmailOrPhone(),
                    loginRequest.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            String refreshToken = jwtUtils.generateRefreshToken(
                ((UserPrincipal) authentication.getPrincipal()).getId(),
                ((UserPrincipal) authentication.getPrincipal()).getEmail()
            );

            UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
            
            // Update last login
            userService.updateLastLogin(userDetails.getId());
            userService.handleSuccessfulLogin(userDetails.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("refreshToken", refreshToken);
            response.put("type", "Bearer");
            response.put("id", userDetails.getId());
            response.put("email", userDetails.getEmail());
            response.put("phone", userDetails.getPhone());
            response.put("roles", userDetails.getAuthorities());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Login error for user {}: {}", loginRequest.getEmailOrPhone(), e.getMessage());
            
            // Handle failed login
            userService.handleFailedLogin(loginRequest.getEmailOrPhone());
            
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid credentials"));
        }
    }

    /**
     * Refresh token endpoint
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        try {
            if (jwtUtils.validateJwtToken(requestRefreshToken) && jwtUtils.isRefreshToken(requestRefreshToken)) {
                Long userId = jwtUtils.getUserIdFromJwtToken(requestRefreshToken);
                String email = jwtUtils.getEmailFromJwtToken(requestRefreshToken);

                String newAccessToken = jwtUtils.generateJwtToken(userId, email);

                Map<String, Object> response = new HashMap<>();
                response.put("token", newAccessToken);
                response.put("refreshToken", requestRefreshToken);
                response.put("type", "Bearer");

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid refresh token"));
            }
        } catch (Exception e) {
            logger.error("Token refresh error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Token refresh failed"));
        }
    }

    /**
     * Logout endpoint
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "User logged out successfully"));
    }

    /**
     * Forgot password endpoint
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            // In a real implementation, this would send an email with reset link
            // For now, we'll just return a success message
            
            var user = userService.findByEmail(request.getEmail());
            if (user.isPresent()) {
                logger.info("Password reset requested for: {}", request.getEmail());
                // TODO: Implement email sending logic
            }

            // Always return success to prevent email enumeration
            return ResponseEntity.ok(Map.of("message", 
                "If the email exists, a password reset link has been sent"));

        } catch (Exception e) {
            logger.error("Forgot password error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "An error occurred"));
        }
    }

    /**
     * Reset password endpoint
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            // In a real implementation, this would validate the reset token
            // For now, we'll implement a basic version
            
            userService.resetPassword(request.getEmail(), request.getNewPassword());
            
            return ResponseEntity.ok(Map.of("message", "Password reset successfully"));

        } catch (RuntimeException e) {
            logger.error("Password reset error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // Request DTOs
    public static class SignupRequest {
        @NotBlank
        @Size(max = 50)
        @Email
        private String email;

        private String phone;

        @NotBlank
        @Size(min = 8, max = 40)
        private String password;

        @NotBlank
        @Size(max = 20)
        private String firstName;

        @NotBlank
        @Size(max = 20)
        private String lastName;

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
    }

    public static class LoginRequest {
        @NotBlank
        private String emailOrPhone;

        @NotBlank
        private String password;

        // Getters and Setters
        public String getEmailOrPhone() { return emailOrPhone; }
        public void setEmailOrPhone(String emailOrPhone) { this.emailOrPhone = emailOrPhone; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class TokenRefreshRequest {
        @NotBlank
        private String refreshToken;

        // Getters and Setters
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }

    public static class ForgotPasswordRequest {
        @NotBlank
        @Email
        private String email;

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class ResetPasswordRequest {
        @NotBlank
        @Email
        private String email;

        @NotBlank
        @Size(min = 8, max = 40)
        private String newPassword;

        private String resetToken;

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        public String getResetToken() { return resetToken; }
        public void setResetToken(String resetToken) { this.resetToken = resetToken; }
    }
}
