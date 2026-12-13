package com.secretsanta.util;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static com.secretsanta.util.RegexConstants.EMAIL_PATTERN;
import static com.secretsanta.util.RegexConstants.PASSWORD_PATTERN;

public final class ValidationUtils {
   private ValidationUtils() {}

   public static String normalizeEmail(String email) {
      return email.trim().toLowerCase(Locale.ROOT);
   }

   public static boolean isValidEmail(String email) {
      if (email == null) return false;
      String normalized = normalizeEmail(email);
      return normalized.length() <= 150 && EMAIL_PATTERN.matcher(normalized).matches();
   }

   public static boolean exceedsPasswordLimit(String password) {
      return password.length() > 72 || password.getBytes(StandardCharsets.UTF_8).length > 72;
   }

   public static boolean isValidPassword(String password) {
      return password != null && !exceedsPasswordLimit(password) &&
         PASSWORD_PATTERN.matcher(password).matches();
   }
}
