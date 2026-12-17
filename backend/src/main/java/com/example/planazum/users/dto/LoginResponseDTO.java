package com.example.planazum.users.dto;

public record LoginResponseDTO(
    String accessToken,
    String tokenType,
    long expiresInSeconds
) {

}
