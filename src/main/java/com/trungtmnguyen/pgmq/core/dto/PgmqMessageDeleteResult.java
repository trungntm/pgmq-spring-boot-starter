package com.trungtmnguyen.pgmq.core.dto;

import java.util.List;

public record PgmqMessageDeleteResult(List<Long> deletedIds, int totalDeleted){

}
