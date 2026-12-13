package com.secretsanta.config;

import com.secretsanta.security.JwtFilter;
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

import com.secretsanta.security.AuthRateLimitFilter;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig{

   private final JwtFilter jwtFilter;

   @Value("${app.frontend-url}")
   private String frontendUrl;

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
               "/api/guest-draws/finish",
               "/api/auth/register",
               "/api/auth/login"
            ).permitAll()

            .requestMatchers("/api/draws", "/api/draws/**")
            .authenticated()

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

         .addFilterBefore(new AuthRateLimitFilter(Clock.systemUTC(), 3, Duration.ofHours(1),
            Set.of("/api/guest-draws/finish")), UsernamePasswordAuthenticationFilter.class)
         .addFilterBefore(
            jwtFilter,
            UsernamePasswordAuthenticationFilter.class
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
