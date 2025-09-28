package com.trungtmnguyen.pgmq.core.converter;

import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateRequest;
import java.util.List;

public interface PgmqMessageConverter {

  <T> List<String> convert(PgmqMessageCreateRequest<List<T>> messageRequest);

  <T> String convert(T object);

  <T> T backward(String payload, Class<T> clazz);

  <T> List<T> backward(List<String> payload, Class<T> clazz);
}
