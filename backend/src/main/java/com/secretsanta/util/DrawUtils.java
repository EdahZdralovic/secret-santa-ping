package com.secretsanta.util;

import com.secretsanta.model.SecretSantaDraw;
import com.secretsanta.model.SecretSantaParticipant;
import com.secretsanta.model.User;
import com.secretsanta.model.enums.DrawStatus;

import java.util.List;

public final class DrawUtils {

   private DrawUtils() {}

   public static boolean isOrganizer(SecretSantaDraw draw, User user) {
      return draw.getCreatedBy().getId().equals(user.getId());
   }

   public static boolean isParticipant(
      List<SecretSantaParticipant> participants,
      User user
   ) {
      if (!user.isEmailVerified()) {
         return false;
      }

      return participants.stream()
         .anyMatch(participant ->
            participant.getUser() != null &&
               participant.getUser().getId().equals(user.getId())
         );
   }

   public static DrawStatus getDrawStatus(SecretSantaDraw draw) {

      if (draw.getFinishedAt() != null) {
         return DrawStatus.FINISHED;
      }

      if (draw.getGeneratedAt() != null) {
         return DrawStatus.GENERATED;
      }

      return DrawStatus.DRAFT;
   }
}
