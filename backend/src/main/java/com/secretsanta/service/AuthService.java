package com.secretsanta.service;

import com.secretsanta.dto.LoginRequestDto;
import com.secretsanta.dto.RegisterRequestDto;
import com.secretsanta.dto.AuthResponse;
import com.secretsanta.dto.UserResponseDto;
import com.secretsanta.model.User;
import com.secretsanta.model.enums.Role;
import com.secretsanta.exception.InvalidCredentialsException;
import com.secretsanta.exception.UserAlreadyExistsException;
import com.secretsanta.repository.UserRepository;

import com.secretsanta.security.JwtService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.secretsanta.validation.AuthRequestValidator;



import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

   private final UserRepository userRepository;
   private final JwtService jwtService;
   private final PasswordEncoder passwordEncoder;
   private final AuthRequestValidator requestValidator;

   @Transactional
   public UserResponseDto register(RegisterRequestDto request) {

      requestValidator.validateRegistration(request);
      String email = normalizeEmail(request.email());

      if (userRepository.existsByEmail(email)) {
         throw new UserAlreadyExistsException();
      }

      User user = new User();

      user.setFirstName(request.firstName().trim());
      user.setLastName(request.lastName().trim());
      user.setEmail(email);
      user.setPasswordHash(
         passwordEncoder.encode(request.password())
      );
      user.setRole(Role.EMPLOYEE);
      user.setActive(true);

      User savedUser = userRepository.save(user);

      return toUserResponse(savedUser);
   }

   public AuthResponse login(LoginRequestDto request) {
      requestValidator.validateLogin(request);

      User user = userRepository
         .findByEmail(normalizeEmail(request.email()))
         .orElseThrow(InvalidCredentialsException::new);

      if (!user.isActive() ||
         !passwordEncoder.matches(
            request.password(),
            user.getPasswordHash()
         )) {

         throw new InvalidCredentialsException();
      }

      String accessToken = jwtService.generateAccessToken(
         user.getEmail(),
         user.getRole()
      );

      return new AuthResponse(
         accessToken,
         toUserResponse(user)
      );
   }

   private UserResponseDto toUserResponse(User user) {
      return new UserResponseDto(
         user.getId(),
         user.getFirstName(),
         user.getLastName(),
         user.getEmail(),
         user.getRole()
      );
   }

   private String normalizeEmail(String email) {
      return email.trim().toLowerCase(Locale.ROOT);
   }
}
