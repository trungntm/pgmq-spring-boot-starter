package com.trungtmnguyen.pgmq.core.exception;

public class PgmqMessageNotFoundException extends PgmqException {

  public PgmqMessageNotFoundException(String message) {
    super(message);
  }

  public PgmqMessageNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
