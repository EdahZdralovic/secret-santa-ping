package com.secretsanta.mapper;

import com.secretsanta.model.*;
import com.secretsanta.dto.response.*;

import java.util.List;

import static com.secretsanta.util.DrawUtils.*;

public final class DrawMapper {

   private DrawMapper() {}

   public static DrawResponse toDrawResponse(
      SecretSantaDraw draw,
      User user,
      List<SecretSantaParticipant> participants
   ) {
      User creator = draw.getCreatedBy();

      String organizerName =
         creator.getFirstName() + " " + creator.getLastName();

      return new DrawResponse(
         draw.getId(),
         draw.getTitle(),
         draw.getDescription(),
         draw.getBudget(),
         draw.getExchangeDate(),
         draw.getPlaceOfExchange(),
         organizerName,
         participants.size(),
         getDrawStatus(draw),
         isOrganizer(draw, user),
         isParticipant(participants, user)
      );
   }

   public static ParticipantResponse toParticipantResponse(
      SecretSantaParticipant participant,
      boolean includePrivateDetails
   ) {
      return new ParticipantResponse(
         participant.getId(),
         participant.getName(),
         includePrivateDetails ? participant.getEmail() : null,
         includePrivateDetails ? participant.getUser() != null : null
      );
   }

   public static PairResponse toPairResponse(SecretSantaPair pair) {

      return new PairResponse(
         pair.getGiver().getId(),
         pair.getGiver().getName(),
         pair.getReceiver().getId(),
         pair.getReceiver().getName()
      );
   }
}
