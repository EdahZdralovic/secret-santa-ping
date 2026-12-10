package com.secretsanta.validation;

import com.secretsanta.dto.request.LoginRequestDto;
import com.secretsanta.dto.request.RegisterRequestDto;
import com.secretsanta.exception.*;
import com.secretsanta.util.StringConstants;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Component
public class AuthRequestValidator {

   private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
   private static final int MAX_PASSWORD_BYTES = 72;

   public void validateRegistration(RegisterRequestDto request) {
      if (request == null) {
         throw new InvalidRequestException("Request body is required");
      }
      validateName(request.firstName(), StringConstants.INVALID_FIRST_NAME);
      validateName(request.lastName(), StringConstants.INVALID_LAST_NAME);
      validateEmail(request.email());
      String password = request.password();
      if (password == null || password.isBlank() || password.length() < 8 || exceedsPasswordLimit(password)) {
         throw new InvalidPasswordException();
      }
   }

   public void validateLogin(LoginRequestDto request) {
      if (request == null) {
         throw new InvalidRequestException("Request body is required");
      }
      validateEmail(request.email());
      if (request.password() == null || request.password().isBlank() || exceedsPasswordLimit(request.password())) {
         throw new InvalidCredentialsException();
      }
   }

   private void validateName(String name, String message) {
      if (name == null || name.isBlank() || name.trim().length() > 100) {
         throw new InvalidRequestException(message);
      }
   }

   private void validateEmail(String email) {
      if (email == null || email.trim().length() > 150 || !EMAIL.matcher(email.trim()).matches()) {
         throw new InvalidEmailException();
      }
   }

   private boolean exceedsPasswordLimit(String password) {
      return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
   }
}
