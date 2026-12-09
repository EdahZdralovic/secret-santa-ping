package com.secretsanta.exception;

import com.secretsanta.util.StringConstants;

public class InvalidCredentialsException extends RuntimeException {

   public InvalidCredentialsException() {
      super(StringConstants.INVALID_CREDENTIALS);
   }
}
