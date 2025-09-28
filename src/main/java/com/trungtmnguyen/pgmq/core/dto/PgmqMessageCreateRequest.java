package com.trungtmnguyen.pgmq.core.dto;

public record PgmqMessageCreateRequest<T> (String queueName, T payload) {

}
