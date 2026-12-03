package br.com.biblioteca.api.dto;

import java.time.Instant;

public record TokenResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        long expiresInSeconds) {
}
