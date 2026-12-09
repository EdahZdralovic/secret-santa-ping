package com.secretsanta.exception;

import com.secretsanta.util.StringConstants;

public class UserAlreadyExistsException extends RuntimeException {

   public UserAlreadyExistsException() {
      super(StringConstants.USER_ALREADY_EXISTS);
   }
}
