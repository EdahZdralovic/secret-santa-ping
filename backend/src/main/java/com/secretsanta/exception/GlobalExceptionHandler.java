package com.secretsanta.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

   private ResponseEntity<Map<String, Object>> buildResponse(
      HttpStatus status,
      RuntimeException ex
   ) {
      return ResponseEntity.status(status).body(
         Map.of(
            "status", status.value(),
            "message", ex.getMessage()
         )
      );
   }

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

   @ExceptionHandler(ResourceNotFoundException.class)
   public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
      return buildResponse(HttpStatus.NOT_FOUND, ex);
   }

   @ExceptionHandler(ForbiddenOperationException.class)
   public ResponseEntity <?> handleForbidden(ForbiddenOperationException ex) {
      return buildResponse(HttpStatus.FORBIDDEN, ex);
   }

   @ExceptionHandler(ConflictException.class)
   public ResponseEntity<?> handleBusinessConflict(ConflictException ex) {
      return buildResponse(HttpStatus.CONFLICT, ex);
   }
}
