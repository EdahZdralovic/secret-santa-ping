package com.secretsanta.dto.response;

import com.secretsanta.model.enums.DrawStatus;
import java.time.LocalDate;

public record DrawResponse(
   Long id,
   String title,
   String description,
   Float budget,
   LocalDate exchangeDate,
   String placeOfExchange,
   String organizerName,
   long participantCount,
   DrawStatus status,
   boolean isOrganizer,
   boolean isParticipant
) {}
