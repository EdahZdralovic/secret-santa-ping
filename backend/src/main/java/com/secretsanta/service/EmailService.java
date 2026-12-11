package com.secretsanta.service;

import com.secretsanta.event.VerificationEmailEvent;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

import static com.secretsanta.util.EmailUtils.*;

@Service
@Slf4j
public class EmailService {

   private final RestClient restClient;
   private final String fromEmail;

   public EmailService(
      @Value("${resend.api-key}") String apiKey,
      @Value("${resend.from-email}") String fromEmail
   ) {
      this.fromEmail = fromEmail;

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
   public void handleVerificationEmail(VerificationEmailEvent event) {

      try {
         sendVerificationEmail(event.email(), event.code(), event.expirationMinutes());
      } catch (RestClientException e) {
         log.warn("Verification email delivery request failed");
      }
   }

   public void sendVerificationEmail(String email, String code, long expirationMinutes) {

      restClient.post()
         .uri("/emails")
         .contentType(MediaType.APPLICATION_JSON)
         .body(Map.of(
            "from", "Secret Santa <" + fromEmail + ">",
            "to", List.of(email),
            "subject", "Verify your Secret Santa email",
            "html", verificationCodeHtml(code, expirationMinutes),
            "text", verificationCodeText(code, expirationMinutes)
         ))
         .retrieve()
         .toBodilessEntity();
   }
}
