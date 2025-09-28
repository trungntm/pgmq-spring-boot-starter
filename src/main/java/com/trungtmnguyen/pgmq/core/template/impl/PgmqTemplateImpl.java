package com.trungtmnguyen.pgmq.core.template.impl;

import com.trungtmnguyen.pgmq.core.exception.PgmqMessageNotFoundException;
import com.trungtmnguyen.pgmq.spring.properties.PgmqProperties;
import com.trungtmnguyen.pgmq.core.template.PgmqTemplate;
import com.trungtmnguyen.pgmq.core.converter.PgmqMessageConverter;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageArchiveResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateRequest;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageDeleteResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqQueueCreateRequest;
import com.trungtmnguyen.pgmq.core.exception.PgmqException;
import com.trungtmnguyen.pgmq.core.client.PgmqMessageClient;
import com.trungtmnguyen.pgmq.core.client.PgmqQueueClient;
import java.util.List;
import java.util.Optional;
import org.springframework.util.Assert;

public class PgmqTemplateImpl implements PgmqTemplate {

  private final PgmqProperties pgmqProperties;
  private final PgmqMessageConverter pgmqConverter;

  private final PgmqQueueClient pgmqQueueClient;
  private final PgmqMessageClient pgmqMessageClient;

  public PgmqTemplateImpl(final PgmqProperties pgmqProperties,
      final PgmqMessageConverter pgmqConverter,
      final PgmqQueueClient pgmqQueueClient,
      final PgmqMessageClient pgmqMessageClient) {
    Assert.notNull(pgmqProperties, "PgmqProperties must not be null");
    Assert.notNull(pgmqConverter, "PgmqConverter must not be null");
    Assert.notNull(pgmqQueueClient, "PgmqQueueClient must not be null");
    Assert.notNull(pgmqMessageClient, "PgmqMessageClient must not be null");
    this.pgmqQueueClient = pgmqQueueClient;
    this.pgmqMessageClient = pgmqMessageClient;
    this.pgmqProperties = pgmqProperties;
    this.pgmqConverter = pgmqConverter;
  }

  @Override
  public void createQueue(PgmqQueueCreateRequest request) {
    pgmqQueueClient.create(request.name());
  }

  @Override
  public void deleteQueue(String name) {
    pgmqQueueClient.drop(name);
  }

  @Override
  public <T> PgmqMessageCreateResult send(PgmqMessageCreateRequest<T> messageRequest) {
    return this.send(messageRequest, pgmqProperties.getDelayInSeconds());
  }

  @Override
  public <T> PgmqMessageCreateResult send(PgmqMessageCreateRequest<T> messageRequest,
      int delayInSeconds) {
    final String messagePayload = pgmqConverter.convert(messageRequest.payload());
    Long messageId = pgmqMessageClient.send(messageRequest.queueName(), messagePayload,
        delayInSeconds);

    return new PgmqMessageCreateResult(List.of(messageId), 1);
  }

  @Override
  public <T> PgmqMessageCreateResult sendBatch(PgmqMessageCreateRequest<List<T>> messageRequest) {
    return this.sendBatch(messageRequest, pgmqProperties.getDelayInSeconds());
  }

  @Override
  public <T> PgmqMessageCreateResult sendBatch(PgmqMessageCreateRequest<List<T>> messageRequest,
      int delayInSeconds) {
    final List<String> messagePayloads = pgmqConverter.convert(messageRequest);
    final List<Long> messageIds = pgmqMessageClient.sendBatch(messageRequest.queueName(),
        messagePayloads, pgmqProperties.getDelayInSeconds());
    return new PgmqMessageCreateResult(messageIds, messagePayloads.size());
  }

  @Override
  public PgmqMessageResult read(String queueName) {
    return read(queueName, pgmqProperties.getVisibilityTimeoutInSeconds());
  }

  @Override
  public PgmqMessageResult read(String queueName, int vt) {
    return pgmqMessageClient.read(queueName, vt)
        .map(pgmqMessage -> new PgmqMessageResult(pgmqMessage.id(), pgmqMessage.readCounter(),
            pgmqMessage.enqueueAt(), pgmqMessage.vt(), pgmqMessage.message()))
        .orElseThrow(() -> new PgmqMessageNotFoundException("Message not found"));
  }

  @Override
  public List<PgmqMessageResult> readBatch(String queueName, int maxMessages) {
    return readBatch(queueName, maxMessages, pgmqProperties.getVisibilityTimeoutInSeconds());
  }

  @Override
  public List<PgmqMessageResult> readBatch(String queueName, int maxMessages, int vt) {
    return pgmqMessageClient.readBatch(queueName, vt, maxMessages)
        .stream()
        .map(pgmqMessage -> new PgmqMessageResult(pgmqMessage.id(), pgmqMessage.readCounter(),
            pgmqMessage.enqueueAt(), pgmqMessage.vt(), pgmqMessage.message()))
        .toList();
  }

  @Override
  public PgmqMessageResult pop(String queueName) {
    return pgmqMessageClient.pop(queueName)
        .map(pgmqMessage -> new PgmqMessageResult(pgmqMessage.id(), pgmqMessage.readCounter(),
            pgmqMessage.enqueueAt(), pgmqMessage.vt(), pgmqMessage.message()))
        .orElseThrow(() -> new PgmqMessageNotFoundException("Message not found"));
  }

  @Override
  public PgmqMessageDeleteResult delete(String queueName, long messageId) {
    return Optional.of(pgmqMessageClient.delete(queueName, messageId))
        .filter(Boolean.TRUE::equals)
        .map((res) -> new PgmqMessageDeleteResult(List.of(messageId), 1))
        .orElseThrow(() -> new PgmqException("Failed to delete message from queue!"));
  }

  @Override
  public PgmqMessageDeleteResult deleteBatch(String queueName, List<Long> messageIds) {
    List<Long> deletedMessageIds = pgmqMessageClient.deleteBatch(queueName, messageIds);
    return new PgmqMessageDeleteResult(deletedMessageIds, deletedMessageIds.size());
  }

  @Override
  public PgmqMessageArchiveResult archive(String queueName, long messageId) {
    return Optional.of(pgmqMessageClient.archive(queueName, messageId))
        .filter(Boolean.TRUE::equals)
        .map((res) -> new PgmqMessageArchiveResult(List.of(messageId), 1))
        .orElseThrow(() -> new PgmqException("Failed to archive message from queue!"));
  }

  @Override
  public PgmqMessageArchiveResult archiveBatch(String queueName, List<Long> messageIds) {
    List<Long> archivedMessageIds = pgmqMessageClient.archiveBatch(queueName, messageIds);
    return new PgmqMessageArchiveResult(archivedMessageIds, archivedMessageIds.size());
  }
}
