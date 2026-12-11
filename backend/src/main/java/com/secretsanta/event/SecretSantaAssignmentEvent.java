package com.secretsanta.event;

import java.time.LocalDate;

public record SecretSantaAssignmentEvent(
   Long drawId,
   String email,
   String participantName,
   String recipientName,
   String groupTitle,
   String groupDescription,
   String organizerName,
   Float budget,
   LocalDate exchangeDate,
   String placeOfExchange
) {}
