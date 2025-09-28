package com.trungtmnguyen.pgmq.core.client;

import com.trungtmnguyen.pgmq.core.model.PgmqQueueMeta;
import java.util.List;

public interface PgmqQueueClient {

  List<PgmqQueueMeta> list();

  void create(String name);

  void drop(String name);
}
