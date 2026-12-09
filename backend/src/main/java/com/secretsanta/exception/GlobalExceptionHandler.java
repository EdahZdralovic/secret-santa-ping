package com.secretsanta.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

   @ExceptionHandler({InvalidRequestException.class, InvalidEmailException.class, InvalidPasswordException.class})
   public ProblemDetail handleInvalidRequest(RuntimeException exception) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
   }

   @ExceptionHandler(InvalidCredentialsException.class)
   public ProblemDetail handleInvalidCredentials(InvalidCredentialsException exception) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
   }

   @ExceptionHandler(UserAlreadyExistsException.class)
   public ProblemDetail handleExistingUser(UserAlreadyExistsException exception) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
   }

   @ExceptionHandler(DataIntegrityViolationException.class)
   public ProblemDetail handleDataConflict(DataIntegrityViolationException exception) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Request conflicts with existing data");
   }

   @ExceptionHandler(HttpMessageNotReadableException.class)
   public ProblemDetail handleUnreadableRequest(HttpMessageNotReadableException exception) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request body must contain valid JSON");
   }
}
