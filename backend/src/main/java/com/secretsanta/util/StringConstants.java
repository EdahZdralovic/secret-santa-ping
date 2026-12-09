package com.secretsanta.util;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class StringConstants{

   public static final String INVALID_CREDENTIALS =
      "Invalid email or password";
   public static final String USER_ALREADY_EXISTS =
      "A user with this email already exists";

   public static final String INVALID_EMAIL =
      "Invalid email address";
   public static final String INVALID_PASSWORD =
      "Password must contain at least 8 characters and must not exceed 72 bytes";
   public static final String INVALID_FIRST_NAME =
      "Invalid first name";
   public static final String INVALID_LAST_NAME =
      "Invalid last name";
}
