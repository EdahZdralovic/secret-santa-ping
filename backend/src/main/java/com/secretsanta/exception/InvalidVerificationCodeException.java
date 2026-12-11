package com.secretsanta.exception;

// Wrong attempts must commit their counter even though the request returns an error.
public class InvalidVerificationCodeException extends InvalidRequestException {
   public InvalidVerificationCodeException(String message) {
      super(message);
   }
}
