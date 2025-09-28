package com.trungtmnguyen.pgmq.core.dto;

import java.time.OffsetDateTime;

public record PgmqMessageResult(Long id, String readCounter, OffsetDateTime enqueueAt,
                                OffsetDateTime vt, String message) {

}
