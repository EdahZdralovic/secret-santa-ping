package com.secretsanta.util;

import java.security.SecureRandom;
import java.util.Locale;

public final class VerificationCodeUtils {
   private static final SecureRandom RANDOM = new SecureRandom();

   private VerificationCodeUtils() {}

   public static String generateCode() {
      return String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
   }

   public static boolean isValidCode(String code) {
      return code != null && code.length() == 6 && code.matches("[0-9]{6}");
   }
}
