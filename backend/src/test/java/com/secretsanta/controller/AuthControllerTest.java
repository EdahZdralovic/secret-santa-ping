package com.secretsanta.controller;

import com.secretsanta.exception.GlobalExceptionHandler;
import com.secretsanta.repository.UserRepository;
import com.secretsanta.security.JwtService;
import com.secretsanta.service.AuthService;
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

   @BeforeEach
   void setUp() {
      users = mock(UserRepository.class);
      var service = new AuthService(users, new JwtService(), new BCryptPasswordEncoder(4), new AuthRequestValidator());
      mvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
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
      for (String password : new String[]{"", "short", "é".repeat(37)}) {
         mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"test@example.com\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isBadRequest());
      }
      verifyNoInteractions(users);
   }

   @Test
   void returnsUnauthorizedForUnknownUser() throws Exception {
      mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
         .content("{\"email\":\"test@example.com\",\"password\":\"wrong-password\"}"))
         .andExpect(status().isUnauthorized());
   }

   @Test
   void returnsConflictForDuplicateEmail() throws Exception {
      when(users.existsByEmail("test@example.com")).thenReturn(true);
      mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
         .content("{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"TEST@example.com\",\"password\":\"valid-password\"}"))
         .andExpect(status().isConflict());
      verify(users, never()).save(any());
   }

   @Test
   void rejectsMalformedJson() throws Exception {
      mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{"))
         .andExpect(status().isBadRequest());
   }
}
