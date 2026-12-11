package com.secretsanta.util;

import com.secretsanta.dto.request.CreateDrawRequest;
import com.secretsanta.dto.request.AddParticipantRequest;
import com.secretsanta.model.SecretSantaDraw;
import com.secretsanta.exception.InvalidRequestException;
import com.secretsanta.exception.InvalidEmailException;
import com.secretsanta.exception.ConflictException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.secretsanta.util.StringConstants.*;

public final class DrawValidator {

   private DrawValidator() {}

   public static void validateDraw(CreateDrawRequest request) {

      if (request == null ||
         request.title() == null ||
         request.title().isBlank() ||
         request.title().trim().length() > 150) {

         throw new InvalidRequestException(INVALID_GROUP_TITLE);
      }

      if (request.exchangeDate() != null && request.exchangeDate().isBefore(LocalDate.now())) {
         throw new InvalidRequestException(INVALID_EXCHANGE_DATE);
      }

      if (request.budget() != null &&
         (!Float.isFinite(request.budget()) ||
            request.budget() < 0 ||
            new BigDecimal(Float.toString(request.budget())).stripTrailingZeros().scale() > 2 ||
            request.budget() >= 100_000_000f)) {

         throw new InvalidRequestException(INVALID_BUDGET);
      }

      if (request.placeOfExchange() != null &&
         request.placeOfExchange().length() > 255) {

         throw new InvalidRequestException(INVALID_LOCATION);
      }
   }

   public static void validateParticipant(AddParticipantRequest request) {

      if (request == null ||
         request.name() == null ||
         request.name().isBlank() ||
         request.name().trim().length() > 201) {

         throw new InvalidRequestException(INVALID_PARTICIPANT_NAME);
      }

      if (request.email() == null ||
         request.email().trim().length() > 150 ||
         !request.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

         throw new InvalidEmailException();
      }
   }

   public static void ensureNotFinished(SecretSantaDraw draw) {

      if (draw.getFinishedAt() != null) {
         throw new ConflictException(DRAW_ALREADY_FINISHED);
      }
   }
}
