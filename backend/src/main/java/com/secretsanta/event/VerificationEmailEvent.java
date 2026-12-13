package com.secretsanta.event;

public record VerificationEmailEvent(String email, String code, long expirationMinutes) {}
