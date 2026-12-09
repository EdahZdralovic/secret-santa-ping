package com.secretsanta.dto;

import com.secretsanta.model.enums.Role;

public record UserResponseDto(
   Long id,
   String firstName,
   String lastName,
   String email,
   Role role
) {}
