package com.trungtmnguyen.pgmq.core.model;

import com.trungtmnguyen.pgmq.core.exception.PgmqException;
import java.time.OffsetDateTime;
import org.springframework.util.StringUtils;

public record PgmqQueueMeta(String name, OffsetDateTime createdAt) {

  public PgmqQueueMeta {
    if (StringUtils.hasText(name)) {
      throw new PgmqException("Queue name can't be null or empty");
    }
  }
}
