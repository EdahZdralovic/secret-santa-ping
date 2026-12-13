package com.secretsanta.dto.response;

public record PairResponse(
   Long giverId,
   String giverName,
   Long receiverId,
   String receiverName
) {}
