package com.secretsanta.dto.request;

import java.time.LocalDate;
import java.util.List;

public record SaveDraftRequest(
   String title, String description, Float budget, LocalDate exchangeDate,
   String placeOfExchange, List<AddParticipantRequest> participants
) {
   public CreateDrawRequest toCreateDrawRequest() {
      return new CreateDrawRequest(title, description, budget, exchangeDate, placeOfExchange);
   }
}
