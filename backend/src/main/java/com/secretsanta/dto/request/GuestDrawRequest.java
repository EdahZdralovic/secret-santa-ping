package com.secretsanta.dto.request;

import com.secretsanta.exception.InvalidRequestException;
import com.secretsanta.util.DrawValidator;
import com.secretsanta.util.ValidationUtils;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public record GuestDrawRequest(UUID previewId, CreateDrawRequest draw, List<AddParticipantRequest> circle) {
   public void validate() {
      DrawValidator.validateDraw(draw);
      if (previewId == null || circle == null || circle.size() < 2 || circle.size() > 20) {
         throw new InvalidRequestException("Guest draws require a preview with 2 to 20 participants.");
      }
      var emails = new HashSet<String>();
      for (var participant : circle) {
         DrawValidator.validateParticipant(participant);
         if (!emails.add(ValidationUtils.normalizeEmail(participant.email()))) {
            throw new InvalidRequestException("Each participant needs a unique email address.");
         }
      }
   }
}
