package com.trungtmnguyen.pgmq.core.exception;

public class PgmqException extends RuntimeException {

  public PgmqException(String message) {
    super(message);
  }

  public PgmqException(String message, Throwable cause) {
    super(message, cause);
  }
}
