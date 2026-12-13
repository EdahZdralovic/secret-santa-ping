package com.secretsanta.exception;

public class InvalidVerificationCodeException extends InvalidRequestException {
   public InvalidVerificationCodeException(String message) {
      super(message);
   }
}
