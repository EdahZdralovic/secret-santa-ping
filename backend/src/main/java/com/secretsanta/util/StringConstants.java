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
      "Use 8–64 characters including uppercase, lowercase, a number and a special character (maximum 72 UTF-8 bytes).";
   public static final String INVALID_FIRST_NAME =
      "Invalid first name";
   public static final String INVALID_LAST_NAME =
      "Invalid last name";

   public static final String DRAW_NOT_FOUND = "Group not found";
   public static final String INVALID_GROUP_TITLE = "Invalid group title";
   public static final String INVALID_BUDGET = "Invalid budget amount";
   public static final String INVALID_EXCHANGE_DATE = "Exchange date cannot be in the past";
   public static final String INVALID_LOCATION = "Invalid exchange location";
   public static final String DRAW_ACCESS_DENIED = "You do not have access to this group";
   public static final String DRAW_ALREADY_FINISHED = "This group has already been finished";
   public static final String DRAW_NOT_GENERATED = "Generate the pairs before finishing";
   public static final String NOT_ENOUGH_PARTICIPANTS = "At least two participants are required";

   public static final String INVALID_PARTICIPANT_NAME = "Invalid participant name";
   public static final String PARTICIPANT_ALREADY_EXISTS = "A participant with this email already exists";
   public static final String PARTICIPANT_NOT_FOUND = "Participant not found";

   public static final String INVALID_VERIFICATION_CODE =
      "Invalid or expired verification code";
   public static final String VERIFICATION_RESEND_TOO_SOON =
      "Please wait 60 seconds before requesting another email";
   public static final String VERIFICATION_ATTEMPTS_EXCEEDED =
      "Too many incorrect codes. Wait 15 minutes, then request a new code.";
}
