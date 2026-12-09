package com.secretsanta.dto;

public record AuthResponse(
   String accessToken,
   UserResponseDto user
) {}
