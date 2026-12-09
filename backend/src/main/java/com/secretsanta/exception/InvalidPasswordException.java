package com.secretsanta.exception;

import com.secretsanta.util.StringConstants;

public class InvalidPasswordException extends RuntimeException {

   public InvalidPasswordException() {
      super(StringConstants.INVALID_PASSWORD);
   }
}
