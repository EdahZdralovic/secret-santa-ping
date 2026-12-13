package com.secretsanta.util;

import com.secretsanta.model.SecretSantaDraw;
import com.secretsanta.model.SecretSantaParticipant;
import com.secretsanta.model.SecretSantaPair;
import com.secretsanta.exception.InvalidRequestException;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.secretsanta.util.StringConstants.NOT_ENOUGH_PARTICIPANTS;

public final class SecretSantaGenerator {

   private static final SecureRandom RANDOM = new SecureRandom();

   private SecretSantaGenerator() {}

   public static List<SecretSantaPair> generate(
      SecretSantaDraw draw,
      List<SecretSantaParticipant> participants
   ) {
      if (participants.size() < 2) {
         throw new InvalidRequestException(NOT_ENOUGH_PARTICIPANTS);
      }

      List<SecretSantaParticipant> shuffled =
         new ArrayList<>(participants);

      Collections.shuffle(shuffled, RANDOM);

      List<SecretSantaPair> pairs = new ArrayList<>();

      for (int i = 0; i < shuffled.size(); i++) {

         SecretSantaParticipant giver = shuffled.get(i);

         SecretSantaParticipant receiver =
            shuffled.get((i + 1) % shuffled.size());

         SecretSantaPair pair = new SecretSantaPair();

         pair.setDraw(draw);
         pair.setGiver(giver);
         pair.setReceiver(receiver);

         pairs.add(pair);
      }

      return pairs;
   }
}
