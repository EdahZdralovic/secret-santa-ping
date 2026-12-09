package com.secretsanta.exception;

import com.secretsanta.util.StringConstants;

public class InvalidEmailException extends RuntimeException {

   public InvalidEmailException() {
      super(StringConstants.INVALID_EMAIL);
   }
}
