package com.secretsanta.controller;

import com.secretsanta.dto.request.LoginRequestDto;
import com.secretsanta.dto.request.RegisterRequestDto;
import com.secretsanta.dto.request.VerifyEmailRequest;
import com.secretsanta.dto.response.AuthResponse;
import com.secretsanta.dto.response.UserResponseDto;
import com.secretsanta.service.AuthService;
import com.secretsanta.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController{

   private final AuthService authService;
   private final EmailVerificationService emailVerificationService;

   @PostMapping("/register")
   public ResponseEntity <UserResponseDto> register(
      @RequestBody RegisterRequestDto request
   ){
      return ResponseEntity
         .status(HttpStatus.CREATED)
         .body(authService.register(request));
   }

   @PostMapping("/login")
   public ResponseEntity <AuthResponse> login(
      @RequestBody LoginRequestDto request
   ){
      return ResponseEntity.ok(
         authService.login(request)
      );
   }

   @GetMapping("/me")
   public ResponseEntity <UserResponseDto> getCurrentUser(
      Authentication authentication
   ){
      return ResponseEntity.ok(
         authService.getCurrentUser(authentication.getName())
      );
   }

   @PostMapping("/verify-email")
   public ResponseEntity <Void> verifyEmail(
      @RequestBody VerifyEmailRequest request,
      Authentication authentication
   ){
      emailVerificationService.verifyEmail(
         authentication.getName(),
         request.code()
      );
      return ResponseEntity.noContent().build();
   }

   @PostMapping("/resend-verification")
   public ResponseEntity<Void> resendVerification(
      Authentication authentication
   ) {
      emailVerificationService.requestVerification(
         authentication.getName()
      );
      return ResponseEntity.noContent().build();
   }
}