package com.secretsanta.dto.response;

public record ParticipantResponse(
   Long id,
   String name,
   String email,
   Boolean linked
) {}
