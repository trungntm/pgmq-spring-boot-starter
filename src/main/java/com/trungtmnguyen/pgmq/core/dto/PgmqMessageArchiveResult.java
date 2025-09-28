package com.trungtmnguyen.pgmq.core.dto;

import java.util.List;

public record PgmqMessageArchiveResult(List<Long> archivedIds, int totalArchived) {

}
