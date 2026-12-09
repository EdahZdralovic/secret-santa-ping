package com.secretsanta.config;

import com.secretsanta.security.JwtFilter;
import com.secretsanta.security.AuthRateLimitFilter;
import java.time.Clock;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig{

   private final JwtFilter jwtFilter;

   @Value("${app.frontend-url}")
   private String frontendUrl;

   @Value("${app.auth.rate-limit.max-attempts:20}")
   private int maxAuthAttempts;

   @Value("${app.auth.rate-limit.window:PT1M}")
   private Duration authAttemptWindow;

   @Bean
   public SecurityFilterChain securityFilterChain(
      HttpSecurity http
   ) throws Exception{

      return http
         .cors(cors -> cors.configurationSource(
            corsConfigurationSource()
         ))
         .csrf(csrf -> csrf.disable())

         .sessionManagement(session ->
            session.sessionCreationPolicy(
               SessionCreationPolicy.STATELESS
            )
         )

         .authorizeHttpRequests(auth -> auth
            .requestMatchers(
               HttpMethod.POST,
               "/api/auth/register",
               "/api/auth/login"
            ).permitAll()

            .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
            .anyRequest().authenticated()
         )

         .exceptionHandling(exception -> exception
            .authenticationEntryPoint(
               (request, response, ex) ->
                  response.setStatus(401)
            )
            .accessDeniedHandler(
               (request, response, ex) ->
                  response.setStatus(403)
            )
         )

         .addFilterBefore(
            jwtFilter,
            UsernamePasswordAuthenticationFilter.class
         )

         .addFilterBefore(
            new AuthRateLimitFilter(Clock.systemUTC(), maxAuthAttempts, authAttemptWindow),
            JwtFilter.class
         )

         .build();
   }

   @Bean
   public PasswordEncoder passwordEncoder(){
      return new BCryptPasswordEncoder(12);
   }

   @Bean
   public CorsConfigurationSource corsConfigurationSource(){

      CorsConfiguration configuration =
         new CorsConfiguration();

      configuration.setAllowedOrigins(
         List.of(frontendUrl)
      );

      configuration.setAllowedMethods(
         List.of(
            "GET", "POST", "PUT",
            "PATCH", "DELETE", "OPTIONS"
         )
      );

      configuration.setAllowedHeaders(
         List.of("Authorization", "Content-Type")
      );

      configuration.setAllowCredentials(false);

      UrlBasedCorsConfigurationSource source =
         new UrlBasedCorsConfigurationSource();

      source.registerCorsConfiguration(
         "/**",
         configuration
      );

      return source;
   }
}
