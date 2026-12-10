package com.secretsanta.dto.response;

public record AuthResponse(
   String accessToken,
   UserResponseDto user
) {}
