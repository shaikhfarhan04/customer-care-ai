package com.customercareai.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                           UserProfile user) {
    public record UserProfile(Long id, Long tenantId, String fullName, String email, String role) {}
}
