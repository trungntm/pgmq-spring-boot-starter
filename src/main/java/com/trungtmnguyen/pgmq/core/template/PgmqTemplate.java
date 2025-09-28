package com.trungtmnguyen.pgmq.core.template;

import com.trungtmnguyen.pgmq.core.dto.PgmqMessageArchiveResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateRequest;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageDeleteResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageResult;
import com.trungtmnguyen.pgmq.core.dto.PgmqQueueCreateRequest;
import java.util.List;

public interface PgmqTemplate {

  void createQueue(PgmqQueueCreateRequest request);

  void deleteQueue(String name);

  <T> PgmqMessageCreateResult send(PgmqMessageCreateRequest<T> messageRequest);

  <T> PgmqMessageCreateResult send(PgmqMessageCreateRequest<T> messageRequest, int delayInSeconds);

  <T> PgmqMessageCreateResult sendBatch(PgmqMessageCreateRequest<List<T>> messageRequest);

  <T> PgmqMessageCreateResult sendBatch(PgmqMessageCreateRequest<List<T>> messageRequest, int delayInSeconds);

  PgmqMessageResult read(String queueName);

  PgmqMessageResult read(String queueName, int vt);

  List<PgmqMessageResult> readBatch(String queueName, int maxMessages);

  List<PgmqMessageResult> readBatch(String queueName, int maxMessages, int vt);

  PgmqMessageResult pop(String queueName);

  PgmqMessageDeleteResult delete(String queueName, long messageId);

  PgmqMessageDeleteResult deleteBatch(String queueName, List<Long> messageIds);

  PgmqMessageArchiveResult archive(String queueName, long messageId);

  PgmqMessageArchiveResult archiveBatch(String queueName, List<Long> messageIds);
}
