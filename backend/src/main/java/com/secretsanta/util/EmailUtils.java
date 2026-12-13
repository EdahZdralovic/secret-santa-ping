package com.secretsanta.util;

import com.secretsanta.event.SecretSantaAssignmentEvent;
import org.springframework.web.util.HtmlUtils;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class EmailUtils {
   private EmailUtils() {}

   public static String verificationCodeHtml(String code, long expirationMinutes) {
      return EmailConstants.VERIFICATION_CODE_HTML.formatted(code, expirationMinutes);
   }

   public static String verificationCodeText(String code, long expirationMinutes) {
      return "Your Ping's Elf verification code is %s. It expires in %d minutes. Enter it in the app while signed into this account. Only the latest code works. Do not share it."
         .formatted(code, expirationMinutes);
   }

   public static String secretSantaAssignment(
      SecretSantaAssignmentEvent event,
      String frontendUrl
   ) {

      String budget = event.budget() == null
         ? "Not specified"
         : String.format(Locale.US, "€%.2f", event.budget());

      String exchangeDate = event.exchangeDate() == null
         ? "Not specified"
         : event.exchangeDate().format(
         DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
      );

      return EmailConstants.ASSIGNMENT_HTML.formatted(
         escape(event.participantName()),
         escape(event.groupTitle()),
         escape(event.recipientName()),
         escape(event.groupTitle()),
         escape(event.groupDescription()),
         escape(event.organizerName()),
         escape(exchangeDate),
         escape(budget),
         escape(event.placeOfExchange()),
         escape(frontendUrl),
         escape(frontendUrl)
      );
   }

   private static String escape(String value) {
      return value == null || value.isBlank()
         ? "Not specified"
         : HtmlUtils.htmlEscape(value);
   }
}
