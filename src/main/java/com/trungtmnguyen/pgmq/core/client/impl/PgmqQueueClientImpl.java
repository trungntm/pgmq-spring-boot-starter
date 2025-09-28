package com.trungtmnguyen.pgmq.core.client.impl;

import com.trungtmnguyen.pgmq.core.exception.PgmqException;
import com.trungtmnguyen.pgmq.core.model.PgmqQueueMeta;
import com.trungtmnguyen.pgmq.core.client.PgmqQueueClient;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcOperations;

public class PgmqQueueClientImpl implements PgmqQueueClient {

  private final JdbcOperations jdbcOperations;

  public PgmqQueueClientImpl(final JdbcOperations jdbcOperations) {
    this.jdbcOperations = jdbcOperations;
  }

  @Override
  public List<PgmqQueueMeta> list() {
    try {
      return jdbcOperations.query("SELECT * FROM pgmq.list_queues()",
          (rs, rowNum) -> new PgmqQueueMeta(rs.getString("queue_name"),
              rs.getObject("created_at", OffsetDateTime.class)));
    } catch (Exception ex) {
      throw new PgmqException("Failed to list queues", ex);
    }
  }

  @Override
  public void create(String name) {
    try {
      jdbcOperations.execute("SELECT pgmq.create('%s')".formatted(name));
    } catch (DataAccessException ex) {
      throw new PgmqException("Failed to create queue", ex);
    }
  }

  @Override
  public void drop(String name) {
    try {
      jdbcOperations.execute("SELECT pgmq.drop_queue('%s')".formatted(name));
    } catch (DataAccessException ex) {
      throw new PgmqException("Failed to create queue", ex);
    }
  }
}
