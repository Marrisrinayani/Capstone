package org.example.crop_d.security;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.entity.User;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Security Utilities
 * Helper methods for extracting user information from JWT tokens
 */
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    /**
     * Extract userId from JWT token in current request
     */
    public Long getCurrentUserId() {
        String token = extractTokenFromRequest();
        if (token != null) {
            return jwtService.extractUserId(token);
        }
        throw new UnauthorizedAccessException("No authentication token found");
    }

    /**
     * Extract email from current authentication
     */
    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        throw new UnauthorizedAccessException("No authenticated user found");
    }

    /**
     * Get current user entity
     */
    public User getCurrentUser() {
        String email = getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedAccessException("User not found"));
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String extractTokenFromRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
        }
        return null;
    }
}
