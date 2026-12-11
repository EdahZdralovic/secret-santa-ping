package com.secretsanta.util;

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
}
