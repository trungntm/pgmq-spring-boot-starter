package com.trungtmnguyen.pgmq.core.client;

import com.trungtmnguyen.pgmq.core.model.PgmqMessageRecord;
import java.util.List;
import java.util.Optional;

public interface PgmqMessageClient {

  Long send(String queueName, String message);

  Long send(String queueName, String message, long delay);

  List<Long> sendBatch(String queueName, List<String> messages);

  List<Long> sendBatch(String queueName, List<String> messages,  int delayInSeconds);

  List<PgmqMessageRecord> readBatch(String queueName, int quantity);

  List<PgmqMessageRecord> readBatch(String queueName, int visibilityTimeoutInSeconds, int quantity);

  Optional<PgmqMessageRecord> read(String queueName);

  Optional<PgmqMessageRecord> read(String queueName, int visibilityTimeoutInSeconds);

  Optional<PgmqMessageRecord> pop(String queueName);

  boolean delete(String queueName, long messageId);

  List<Long> deleteBatch(String queueName, List<Long> messageIds);

  boolean archive(String queueName, long messageId);

  List<Long> archiveBatch(String queueName, List<Long> messageIds);
}
