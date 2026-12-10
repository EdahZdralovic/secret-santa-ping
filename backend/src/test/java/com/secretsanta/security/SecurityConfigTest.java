package com.secretsanta.security;

import com.secretsanta.HealthController;
import com.secretsanta.config.SecurityConfig;
import com.secretsanta.model.User;
import com.secretsanta.model.enums.Role;
import com.secretsanta.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitConfig(SecurityConfigTest.TestConfig.class)
@WebAppConfiguration
@TestPropertySource(properties = {
   "app.frontend-url=http://localhost:3000",
   "jwt.secret=test-only-signing-key-with-at-least-32-bytes",
   "jwt.expiration=60000"
})
class SecurityConfigTest {
   @Autowired private WebApplicationContext context;
   @Autowired private FilterChainProxy securityFilter;
   @Autowired private UserRepository users;
   @Autowired private JwtService jwt;
   private MockMvc mvc;

   @BeforeEach
   void setUp() {
      reset(users);
      mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilter).build();
   }

   @Test
   void healthIsPublicButProtectedRoutesRejectAnonymousAndInvalidTokens() throws Exception {
      mvc.perform(get("/api/health")).andExpect(status().isOk());
      mvc.perform(get("/api/private")).andExpect(status().isUnauthorized());
      mvc.perform(get("/api/private").header("Authorization", "Bearer invalid"))
         .andExpect(status().isUnauthorized());
   }

   @Test
   void acceptsActiveUsersAndRejectsDeactivatedUsersWithSameToken() throws Exception {
      User user = new User();
      user.setEmail("test@example.com");
      user.setRole(Role.EMPLOYEE);
      when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
      String token = jwt.generateAccessToken(user.getEmail(), user.getRole());
      mvc.perform(get("/api/private").header("Authorization", "Bearer " + token))
         .andExpect(status().isOk());
      user.setActive(false);
      mvc.perform(get("/api/private").header("Authorization", "Bearer " + token))
         .andExpect(status().isUnauthorized());
   }

   @Configuration
   @EnableWebMvc
   @Import({SecurityConfig.class, JwtFilter.class, JwtService.class, HealthController.class, PrivateController.class})
   static class TestConfig {
      @Bean
      UserRepository userRepository() { return mock(UserRepository.class); }
   }

   @RestController
   static class PrivateController {
      @GetMapping("/api/private")
      String privateEndpoint() { return "ok"; }
   }
}
