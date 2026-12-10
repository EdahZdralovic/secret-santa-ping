package com.secretsanta.dto.request;

public record RegisterRequestDto(
   String firstName,
   String lastName,
   String email,
   String password
){}
