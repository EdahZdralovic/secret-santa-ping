package com.secretsanta.service;

import com.secretsanta.event.SecretSantaAssignmentEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.secretsanta.dto.request.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class EmailServiceTest {
   private MockRestServiceServer server;
   private EmailService service;

   @BeforeEach
   void setUp() {
      var builder = RestClient.builder().baseUrl("https://api.resend.com");
      server = MockRestServiceServer.bindTo(builder).build();
      service = new EmailService("test-key", "santa@example.com", "https://santa.example.com/");
      ReflectionTestUtils.setField(service, "restClient", builder.build());
   }

   @Test
   void guestBatchUsesThePreviewOrderAndOneAddressPerMessage() {
      var request = new GuestDrawRequest(UUID.randomUUID(), new CreateDrawRequest("Winter", null, null, null, null),
         List.of(new AddParticipantRequest("Alice", "ALICE@example.com"), new AddParticipantRequest("Bob", "bob@example.com")));
      request.validate();
      server.expect(requestTo("https://api.resend.com/emails/batch"))
         .andExpect(header("Idempotency-Key", "guest-draw/" + request.previewId()))
         .andExpect(jsonPath("$.length()").value(2))
         .andExpect(jsonPath("$[0].to.length()").value(1))
         .andExpect(jsonPath("$[0].to[0]").value("alice@example.com"))
         .andExpect(jsonPath("$[0].text").value(containsString("is Bob.")))
         .andExpect(jsonPath("$[0].html").value(containsString("Bob")))
         .andExpect(jsonPath("$[0].html").value(containsString("https://santa.example.com/login")))
         .andExpect(jsonPath("$[1].to[0]").value("bob@example.com"))
         .andExpect(jsonPath("$[1].text").value(containsString("is Alice.")))
         .andExpect(jsonPath("$[1].html").value(containsString("Alice")))
         .andExpect(jsonPath("$[1].html").value(containsString("https://santa.example.com/login")))
         .andRespond(withSuccess());
      service.sendGuestAssignments(request);
      server.verify();
   }

   @Test
   void sendsPrivateAssignmentWithExchangeDetailsAndEscapesUserInput() {
      server.expect(requestTo("https://api.resend.com/emails"))
         .andExpect(jsonPath("$.to.length()").value(1))
         .andExpect(jsonPath("$.to[0]").value("guest@example.com"))
         .andExpect(jsonPath("$.from").value("Secret Santa <santa@example.com>"))
         .andExpect(jsonPath("$.html").value(containsString("Alex &amp; Sam")))
         .andExpect(jsonPath("$.html").value(containsString("Office lounge")))
         .andExpect(jsonPath("$.html").value(containsString("December 25, 2026")))
         .andExpect(jsonPath("$.html").value(containsString("$25.00")))
         .andExpect(jsonPath("$.html").value(containsString("https://santa.example.com/login")))
         .andRespond(withSuccess("{\"id\":\"test-email\"}", MediaType.APPLICATION_JSON));

      service.handleSecretSantaAssignment(event("guest@example.com"));
      server.verify();
   }

   @Test
   void providerFailureDoesNotPreventSendingTheNextAssignment() {
      server.expect(requestTo("https://api.resend.com/emails"))
         .andRespond(withStatus(HttpStatus.FORBIDDEN));
      server.expect(requestTo("https://api.resend.com/emails"))
         .andExpect(jsonPath("$.to[0]").value("next@example.com"))
         .andRespond(withSuccess());

      assertThatCode(() -> {
         service.handleSecretSantaAssignment(event("guest@example.com"));
         service.handleSecretSantaAssignment(event("next@example.com"));
      }).doesNotThrowAnyException();
      server.verify();
   }

   private SecretSantaAssignmentEvent event(String email) {
      return new SecretSantaAssignmentEvent(10L, email, "Guest", "Alex & Sam", "Winter exchange",
         "Bring a gift", "Host", 25f, LocalDate.of(2026, 12, 25), "Office lounge");
   }
}
