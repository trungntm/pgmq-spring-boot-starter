package com.trungtmnguyen.pgmq.core.dto;

import java.util.List;

public record PgmqMessageCreateResult(List<Long> messageIds, int totalSent) {

}
