package com.secretsanta.service;

import com.secretsanta.event.SecretSantaAssignmentEvent;
import com.secretsanta.event.VerificationEmailEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.secretsanta.dto.request.GuestDrawRequest;
import com.secretsanta.util.ValidationUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.secretsanta.util.EmailUtils.*;

@Service
@Slf4j
public class EmailService{

   private final RestClient restClient;
   private final String fromEmail;
   private final String frontendUrl;

   public EmailService(
      @Value("${resend.api-key}") String apiKey,
      @Value("${resend.from-email}") String fromEmail,
      @Value("${app.frontend-url}") String frontendUrl
   ){
      this.fromEmail = fromEmail;
      this.frontendUrl = frontendUrl.replaceAll("/+$", "");

      SimpleClientHttpRequestFactory factory =
         new SimpleClientHttpRequestFactory();

      factory.setConnectTimeout(5000);
      factory.setReadTimeout(10000);

      this.restClient = RestClient.builder()
         .baseUrl("https://api.resend.com")
         .requestFactory(factory)
         .defaultHeader("Authorization", "Bearer " + apiKey)
         .build();
   }

   @TransactionalEventListener
   public void handleVerificationEmail(VerificationEmailEvent event){

      try{
         sendVerificationEmail(
            event.email(),
            event.code(),
            event.expirationMinutes()
         );

      } catch(RestClientException e){
         log.warn("Verification email delivery request failed");
      }
   }

   @TransactionalEventListener
   public void handleSecretSantaAssignment(SecretSantaAssignmentEvent event){

      try{
         sendAssignmentEmail(event);

      } catch(RestClientException e){
         log.warn(
            "Failed to send assignment email for draw {} ({}): check Resend delivery settings",
            event.drawId(),
            e instanceof RestClientResponseException response
               ? "HTTP " + response.getStatusCode().value() : "connection failure"
         );
      }
   }

   public void sendVerificationEmail(
      String email,
      String code,
      long expirationMinutes
   ){
      sendEmail(
         email,
         "Verify your Secret Santa email",
         verificationCodeHtml(code, expirationMinutes),
         verificationCodeText(code, expirationMinutes)
      );
   }

   public void sendAssignmentEmail(SecretSantaAssignmentEvent event){

      sendEmail(
         event.email(),
         "Your Secret Santa assignment is ready!",
         secretSantaAssignment(event, frontendUrl),
         null
      );
   }

   public void sendGuestAssignments(GuestDrawRequest request) {
      var messages = new ArrayList<Map<String, Object>>();
      var circle = request.circle();
      var draw = request.draw();
      for (int i = 0; i < circle.size(); i++) {
         var giver = circle.get(i);
         var recipient = circle.get((i + 1) % circle.size());
         var text = new StringBuilder()
            .append("Your Secret Santa recipient for ").append(draw.title().trim())
            .append(" is ").append(recipient.name().trim()).append(".\n");
         if (draw.exchangeDate() != null) text.append("\nExchange date: ").append(draw.exchangeDate());
         if (draw.placeOfExchange() != null) text.append("\nLocation: ").append(draw.placeOfExchange());
         if (draw.budget() != null) text.append("\nGift budget: €").append(draw.budget());
         var event = new SecretSantaAssignmentEvent(
            0L,
            ValidationUtils.normalizeEmail(giver.email()),
            giver.name().trim(),
            recipient.name().trim(),
            draw.title().trim(),
            draw.description(),
            "Group organizer",
            draw.budget(),
            draw.exchangeDate(),
            draw.placeOfExchange()
         );
         messages.add(Map.of(
            "from", "Secret Santa <" + fromEmail + ">",
            "to", List.of(ValidationUtils.normalizeEmail(giver.email())),
            "subject", "Your Secret Santa assignment is ready!",
            "html", secretSantaAssignment(event, frontendUrl),
            "text", text.toString()
         ));
      }
      restClient.post().uri("/emails/batch")
         .header("Idempotency-Key", "guest-draw/" + request.previewId())
         .contentType(MediaType.APPLICATION_JSON).body(messages)
         .retrieve().toBodilessEntity();
   }

   private void sendEmail(
      String email,
      String subject,
      String html,
      String text
   ){
      Map <String, Object> body = new HashMap <>();

      body.put("from", "Secret Santa <" + fromEmail + ">");
      body.put("to", List.of(email));
      body.put("subject", subject);
      body.put("html", html);

      if(text != null){
         body.put("text", text);
      }

      restClient.post()
         .uri("/emails")
         .contentType(MediaType.APPLICATION_JSON)
         .body(body)
         .retrieve()
         .toBodilessEntity();
   }
}
