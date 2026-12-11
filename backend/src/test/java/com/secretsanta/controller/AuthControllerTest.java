package com.secretsanta.controller;

import com.secretsanta.exception.GlobalExceptionHandler;
import com.secretsanta.repository.UserRepository;
import com.secretsanta.security.JwtService;
import com.secretsanta.service.AuthService;
import com.secretsanta.service.ParticipantLinkService;
import com.secretsanta.service.EmailVerificationService;
import com.secretsanta.validation.AuthRequestValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {
   private MockMvc mvc;
   private UserRepository users;
   private EmailVerificationService emailVerificationService;

   @BeforeEach
   void setUp() {
      users = mock(UserRepository.class);
      emailVerificationService = mock(EmailVerificationService.class);
      var service = new AuthService(
         users,
         new JwtService(),
         new BCryptPasswordEncoder(4),
         new AuthRequestValidator(),
         mock(ParticipantLinkService.class),
         emailVerificationService
      );
      mvc = MockMvcBuilders.standaloneSetup(new AuthController(service, emailVerificationService))
         .setControllerAdvice(new GlobalExceptionHandler()).build();
   }

   @Test
   void rejectsMissingFieldsBeforeDatabaseAccess() throws Exception {
      mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
         .andExpect(status().isBadRequest());
      mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
         .andExpect(status().isBadRequest());
      verifyNoInteractions(users);
   }

   @Test
   void rejectsInvalidRegistrationAndMultibytePasswords() throws Exception {
      for (String password : new String[]{"", "short", "é".repeat(35) + "Aa1!", "abcdefgh!", "ABCDEFG1!", "MissingNumber!", "MissingSymbol1", "Aa1!" + "a".repeat(61)}) {
         mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"test@example.com\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isBadRequest());
      }
      verifyNoInteractions(users);
   }

   @Test
   void rejectsMalformedOrOversizedEmailsAtBothAuthEndpoints() throws Exception {
      for (String email : new String[]{"alex@gmail", "a b@example.com", "a".repeat(150) + "@example.com"}) {
         for (String endpoint : new String[]{"login", "register"}) {
            var body = """
               {"firstName":"Test","lastName":"User","email":"%s","password":"Valid-pass1"}
               """.formatted(email);
            mvc.perform(post("/api/auth/" + endpoint).contentType(MediaType.APPLICATION_JSON).content(body))
               .andExpect(status().isBadRequest());
         }
      }
      verifyNoInteractions(users);
   }

   @Test
   void returnsUnauthorizedForUnknownUser() throws Exception {
      mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
         .content("{\"email\":\"test@example.com\",\"password\":\"wrong-password\"}"))
         .andExpect(status().isUnauthorized());
      verify(users).findByEmail("test@example.com");
   }

   @Test
   void returnsConflictForDuplicateEmail() throws Exception {
      when(users.existsByEmail("test@example.com")).thenReturn(true);
      mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
         .content("{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"TEST@example.com\",\"password\":\"Valid-pass1\"}"))
         .andExpect(status().isConflict());
      verify(users, never()).save(any());
   }

   @Test
   void rejectsMalformedJson() throws Exception {
      mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{"))
         .andExpect(status().isBadRequest());
   }

   @Test
   void registrationRequestsCodeForNormalizedEmail() throws Exception {
      when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
      mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
         .content("{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"TEST@example.com\",\"password\":\"Valid-pass1\"}"))
         .andExpect(status().isCreated());
      verify(emailVerificationService).requestVerification("test@example.com");
   }

   @Test
   void verificationAcceptsCodeAndBindsItToAuthenticatedAccount() throws Exception {
      var authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
         "test@example.com", null, java.util.List.of());
      mvc.perform(post("/api/auth/verify-email").principal(authentication)
         .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"012345\"}"))
         .andExpect(status().isNoContent());
      verify(emailVerificationService).verifyEmail("test@example.com", "012345");
   }

   @Test
   void resendUsesAuthenticatedAccount() throws Exception {
      var authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
         "test@example.com", null, java.util.List.of());
      mvc.perform(post("/api/auth/resend-verification").principal(authentication))
         .andExpect(status().isNoContent());
      verify(emailVerificationService).requestVerification("test@example.com");
   }
}
