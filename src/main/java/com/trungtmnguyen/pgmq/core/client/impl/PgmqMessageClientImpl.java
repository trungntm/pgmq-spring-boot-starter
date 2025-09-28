package com.trungtmnguyen.pgmq.core.client.impl;

import com.trungtmnguyen.pgmq.core.exception.PgmqException;
import com.trungtmnguyen.pgmq.core.model.PgmqMessageRecord;
import com.trungtmnguyen.pgmq.core.client.PgmqMessageClient;
import com.trungtmnguyen.pgmq.spring.properties.PgmqProperties;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcOperations;

public class PgmqMessageClientImpl implements PgmqMessageClient {

  private final JdbcOperations jdbcOperations;

  public PgmqMessageClientImpl(final JdbcOperations jdbcOperations) {
    this.jdbcOperations = jdbcOperations;
  }

  @Override
  public Long send(String queueName, String message) {
    return this.send(queueName, message, 0);
  }

  @Override
  public Long send(String queueName, String message, long delay) {
    try {
      return Optional.ofNullable(
              jdbcOperations.queryForObject("SELECT * FROM pgmq.send(?::TEXT, ?::JSONB, ?::INTEGER)",
                  (rs, rowNum) -> rs.getLong(1), queueName, message, delay))
          .orElseThrow(() -> new PgmqException("No message Id provided for sent message"));
    } catch (Exception ex) {
      throw new PgmqException("Failed to send message", ex);
    }
  }

  @Override
  public List<Long> sendBatch(String queueName, List<String> messages) {
    return this.sendBatch(queueName, messages, 0);
  }

  @Override
  public List<Long> sendBatch(String queueName, List<String> messages, int delayInSeconds) {
    try {
      return jdbcOperations.query("SELECT * FROM pgmq.send_batch(?::TEXT, ?::JSONB[], ?::INTEGER)",
          (rs, rowNum) -> rs.getLong(1), queueName, messages.toArray(String[]::new),
          delayInSeconds);
    } catch (Exception ex) {
      throw new PgmqException("Failed to send message", ex);
    }
  }

  @Override
  public List<PgmqMessageRecord> readBatch(String queueName, int quantity) {
    return this.readBatch(queueName, 0, quantity);
  }

  @Override
  public List<PgmqMessageRecord> readBatch(String queueName, int visibilityTimeoutInSeconds,
      int quantity) {
    try {
      return jdbcOperations.query("SELECT * FROM pgmq.read(?::TEXT, ?::INTEGER, ?::INTEGER)",
          (rs, rowNum) -> new PgmqMessageRecord(
              rs.getLong("msg_id"),
              rs.getString("read_ct"),
              rs.getObject("enqueued_at", OffsetDateTime.class),
              rs.getObject("vt", OffsetDateTime.class),
              rs.getString("message")
          ), queueName, visibilityTimeoutInSeconds, quantity);
    } catch (Exception ex) {
      throw new PgmqException("Failed to read message", ex);
    }
  }

  @Override
  public Optional<PgmqMessageRecord> read(String queueName) {
    return this.read(queueName, 0);
  }

  @Override
  public Optional<PgmqMessageRecord> read(String queueName, int visibilityTimeoutInSeconds) {
    return DataAccessUtils.optionalResult(this.readBatch(queueName, visibilityTimeoutInSeconds, 1));
  }

  @Override
  public Optional<PgmqMessageRecord> pop(String queueName) {
    try {
      return DataAccessUtils.optionalResult(jdbcOperations.query("SELECT * FROM pgmq.pop(?)",
          (rs, rowNum) -> new PgmqMessageRecord(
              rs.getLong("msg_id"),
              rs.getString("read_ct"),
              rs.getObject("enqueued_at", OffsetDateTime.class),
              rs.getObject("vt", OffsetDateTime.class),
              rs.getString("message")
          ), queueName));
    } catch (Exception ex) {
      throw new PgmqException("Failed to pop message", ex);
    }
  }

  @Override
  public boolean delete(String queueName, long messageId) {
    return Optional.ofNullable(
            jdbcOperations.queryForObject("SELECT * FROM pgmq.delete(?, ?)", Boolean.class,
                queueName, messageId))
        .orElseThrow(() -> new PgmqException("Failed to delete message from queue!"));
  }

  @Override
  public List<Long> deleteBatch(String queueName, List<Long> messageIds) {
    try {
      return jdbcOperations.query("SELECT * FROM pgmq.delete(?, ?)",
          (rs, rowNumber) -> rs.getLong(1), queueName, messageIds.toArray(Long[]::new));
    } catch (Exception ex) {
      throw new PgmqException("Failed to delete messages from queue!", ex);
    }
  }

  @Override
  public boolean archive(String queueName, long messageId) {
    return Optional.ofNullable(jdbcOperations.queryForObject("SELECT * FROM pgmq.archive(?, ?)",
            Boolean.class, queueName, messageId))
        .orElseThrow(() -> new PgmqException("Failed to archive message from queue!"));
  }

  @Override
  public List<Long> archiveBatch(String queueName, List<Long> messageIds) {
    try {
      return jdbcOperations.query("SELECT * FROM pgmq.archive(?, ?)",
          (rs, rowNum) -> rs.getLong(1), queueName, messageIds.toArray(Long[]::new));
    } catch (Exception ex) {
      throw new PgmqException("Failed to delete messages from queue!", ex);
    }
  }
}
