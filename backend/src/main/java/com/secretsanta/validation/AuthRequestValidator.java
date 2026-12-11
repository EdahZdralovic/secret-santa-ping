package com.secretsanta.validation;

import com.secretsanta.dto.request.LoginRequestDto;
import com.secretsanta.dto.request.RegisterRequestDto;
import com.secretsanta.exception.*;
import com.secretsanta.util.StringConstants;
import org.springframework.stereotype.Component;

import static com.secretsanta.util.ValidationUtils.exceedsPasswordLimit;
import static com.secretsanta.util.ValidationUtils.isValidEmail;
import static com.secretsanta.util.ValidationUtils.isValidPassword;

@Component
public class AuthRequestValidator {

   public void validateRegistration(RegisterRequestDto request) {
      if (request == null) {
         throw new InvalidRequestException("Request body is required");
      }
      validateName(request.firstName(), StringConstants.INVALID_FIRST_NAME);
      validateName(request.lastName(), StringConstants.INVALID_LAST_NAME);
      validateEmail(request.email());

      if (!isValidPassword(request.password())) {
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
      if (!isValidEmail(email)) {
         throw new InvalidEmailException();
      }
   }
}
