package com.secretsanta.util;

import java.util.regex.Pattern;

public final class RegexConstants {
   private RegexConstants() {}

   public static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", Pattern.UNICODE_CHARACTER_CLASS);

   public static final Pattern PASSWORD_PATTERN =
      Pattern.compile(
         "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9\\s]).{8,64}$", Pattern.UNICODE_CHARACTER_CLASS
      );
}
