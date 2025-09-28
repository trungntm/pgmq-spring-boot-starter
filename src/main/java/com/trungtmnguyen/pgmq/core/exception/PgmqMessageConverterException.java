package com.trungtmnguyen.pgmq.core.exception;

public class PgmqMessageConverterException extends PgmqException {

  public PgmqMessageConverterException(String message) {
    super(message);
  }

  public PgmqMessageConverterException(String message, Throwable cause) {
    super(message, cause);
  }
}
