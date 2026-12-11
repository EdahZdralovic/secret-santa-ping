package com.secretsanta.util;

import com.secretsanta.event.SecretSantaAssignmentEvent;
import org.springframework.web.util.HtmlUtils;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class EmailUtils {
   private EmailUtils() {}

   public static String verificationCodeHtml(String code, long expirationMinutes) {
      return """
         <div style="background:#FBF7EE;padding:32px 16px;font-family:Arial,sans-serif;color:#1A362D;">
           <div style="max-width:480px;margin:auto;background:#FFFDFA;border:1px solid #DCDACD;border-radius:20px;padding:32px;text-align:center;">
             <p style="font-size:12px;letter-spacing:3px;color:#A6392E;">SECRET SANTA</p>
             <h1 style="font-family:Georgia,serif;font-size:32px;">Your verification code</h1>
             <p style="color:#52655B;line-height:1.6;">Enter this code in Secret Santa to verify your email and unlock your invitations.</p>
             <div style="background:#E3EDE4;border-radius:12px;padding:22px;font-family:monospace;font-size:36px;letter-spacing:8px;font-weight:bold;">%s</div>
             <p style="color:#52655B;line-height:1.6;">This code expires in %d minutes. Only the latest code works.</p>
             <p style="font-size:13px;color:#52655B;">Sign in with the account that received this email. Do not share this code.</p>
             <hr style="border:0;border-top:1px solid #DCDACD;margin:24px 0;">
             <p style="font-size:12px;color:#52655B;">If you did not request this email, you can ignore it.</p>
           </div>
         </div>
         """.formatted(code, expirationMinutes);
   }

   public static String verificationCodeText(String code, long expirationMinutes) {
      return "Your Secret Santa verification code is %s. It expires in %d minutes. Enter it in the app while signed into this account. Only the latest code works. Do not share it."
         .formatted(code, expirationMinutes);
   }

   public static String secretSantaAssignment(
      SecretSantaAssignmentEvent event,
      String frontendUrl
   ) {

      String budget = event.budget() == null
         ? "Not specified"
         : String.format(Locale.US, "$%.2f", event.budget());

      String exchangeDate = event.exchangeDate() == null
         ? "Not specified"
         : event.exchangeDate().format(
         DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
      );

      return """
         <!DOCTYPE html>
         <html lang="en">
         <body style="margin:0;padding:24px;background:#FBF7EE;
                      font-family:Arial,sans-serif;color:#1A362D;">

            <div style="max-width:560px;margin:auto;">

               <h2 style="text-align:center;">
                  Secret Santa
               </h2>

               <div style="background:#FFFDFA;border:1px solid #DCDACD;
                           border-radius:16px;overflow:hidden;">

                  <div style="background:#1A362D;padding:32px;
                              text-align:center;color:#FFFDFA;">

                     <p style="color:#E8C58B;font-size:12px;
                               letter-spacing:2px;">
                        THE NAMES HAVE BEEN DRAWN
                     </p>

                     <h1 style="font-family:Georgia,serif;">
                        Hello, %s!
                     </h1>

                     <p>Your Secret Santa assignment is here.</p>
                  </div>

                  <div style="padding:28px;">

                     <p>
                        You've been invited to participate in
                        <strong>%s</strong>.
                     </p>

                     <div style="background:#E3EDE4;padding:28px;
                                 border-radius:12px;text-align:center;">

                        <p style="font-size:32px;">&#127873;</p>

                        <p style="font-size:12px;letter-spacing:1px;">
                           YOU'RE BUYING A GIFT FOR
                        </p>

                        <h1 style="font-family:Georgia,serif;">
                           %s
                        </h1>

                        <p>Keep it a secret!</p>
                     </div>

                     <h3>Exchange details</h3>

                     <p><strong>Group:</strong> %s</p>
                     <p><strong>Description:</strong> %s</p>
                     <p><strong>Hosted by:</strong> %s</p>
                     <p><strong>Exchange date:</strong> %s</p>
                     <p><strong>Gift budget:</strong> %s</p>
                     <p><strong>Location:</strong> %s</p>

                     <hr style="border:0;border-top:1px solid #DCDACD;
                                margin:24px 0;">

                     <p>
                        Log in to view your exchange and the
                        other participants.
                     </p>

                     <div style="text-align:center;margin:24px 0;">

                        <a href="%s/login"
                           style="display:block;background:#A6392E;
                                  color:white;padding:14px;
                                  border-radius:8px;
                                  text-decoration:none;">
                           Log in to Secret Santa
                        </a>

                        <p style="font-size:14px;">
                           Don't have an account?
                        </p>

                        <a href="%s/register"
                           style="display:block;border:1px solid #1A362D;
                                  color:#1A362D;padding:14px;
                                  border-radius:8px;
                                  text-decoration:none;">
                           Create an account
                        </a>

                     </div>

                     <p style="font-size:13px;color:#52655B;">
                        Register using the email address that received
                        this invitation and verify your account to
                        access your group.
                     </p>

                     <p style="font-size:13px;color:#52655B;">
                        Happy gifting! — Secret Santa Team
                     </p>

                  </div>
               </div>
            </div>
         </body>
         </html>
         """.formatted(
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


