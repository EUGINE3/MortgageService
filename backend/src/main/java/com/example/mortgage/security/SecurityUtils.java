package com.example.mortgage.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;
import java.util.UUID;

/**
 * Utility class for security-related operations.
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Utility class
    }

    /**
     * Get the current authenticated user's ID from JWT token.
     */
    public static Optional<UUID> getCurrentUserId() {
        return getCurrentJwt()
                .map(jwt -> jwt.getClaimAsString("sub"))
                .map(UUID::fromString);
    }

    /**
     * Get the current authenticated user's username from JWT token.
     */
    public static Optional<String> getCurrentUsername() {
        return getCurrentJwt()
                .map(jwt -> jwt.getClaimAsString("preferred_username"));
    }

    /**
     * Get the current authenticated user's email from JWT token.
     */
    public static Optional<String> getCurrentUserEmail() {
        return getCurrentJwt()
                .map(jwt -> jwt.getClaimAsString("email"));
    }

    /**
     * Check if the current user has a specific role.
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(roleWithPrefix));
    }

    /**
     * Check if the current user is an applicant.
     */
    public static boolean isApplicant() {
        return hasRole("APPLICANT");
    }

    /**
     * Check if the current user is an officer.
     */
    public static boolean isOfficer() {
        return hasRole("OFFICER");
    }

    /**
     * Get the current JWT token.
     */
    public static Optional<Jwt> getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            return Optional.of(jwtAuth.getToken());
        }
        return Optional.empty();
    }

    /**
     * Get the trace ID from the current JWT token for correlation.
     */
    public static Optional<String> getTraceId() {
        return getCurrentJwt()
                .map(jwt -> jwt.getClaimAsString("trace_id"));
    }
}
