package com.secretsanta.security;

import com.secretsanta.model.enums.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

   @Value("${jwt.secret}")
   private String secretKey;

   @Value("${jwt.expiration}")
   private long expiration;

   private SecretKey getSigningKey() {
      return Keys.hmacShaKeyFor(
         secretKey.getBytes(StandardCharsets.UTF_8)
      );
   }

   public String generateAccessToken(String email, Role role) {
      return Jwts.builder()
         .subject(email)
         .claim("role", role.name())
         .claim("type", "access")
         .issuedAt(new Date())
         .expiration(new Date(
            System.currentTimeMillis() + expiration
         ))
         .signWith(getSigningKey())
         .compact();
   }

   public String extractEmail(String token) {
      return Jwts.parser()
         .verifyWith(getSigningKey())
         .require("type", "access")
         .build()
         .parseSignedClaims(token)
         .getPayload()
         .getSubject();
   }
}