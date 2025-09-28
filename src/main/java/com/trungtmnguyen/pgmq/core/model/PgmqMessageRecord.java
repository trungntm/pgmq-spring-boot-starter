package com.trungtmnguyen.pgmq.core.model;

import com.trungtmnguyen.pgmq.core.exception.PgmqException;
import java.time.OffsetDateTime;
import org.springframework.util.StringUtils;

public record PgmqMessageRecord(Long id, String readCounter, OffsetDateTime enqueueAt,
                                OffsetDateTime vt, String message) {

  public PgmqMessageRecord {
    if (!StringUtils.hasText(message)) throw new PgmqException("Message could not be null or empty");
  }

  public PgmqMessageRecord(String message, OffsetDateTime vt) {
    this(null, null, null, vt, message);
  }
}
