package com.trungtmnguyen.pgmq.core.converter.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trungtmnguyen.pgmq.core.converter.PgmqMessageConverter;
import com.trungtmnguyen.pgmq.core.dto.PgmqMessageCreateRequest;
import com.trungtmnguyen.pgmq.core.exception.PgmqMessageConverterException;
import java.util.List;
import org.springframework.util.Assert;

public class PgmqMessageJacksonConverterImpl implements PgmqMessageConverter {

  private final ObjectMapper objectMapper;

  public PgmqMessageJacksonConverterImpl(final ObjectMapper objectMapper) {
    Assert.notNull(objectMapper, "ObjectMapper must not be null");
    this.objectMapper = objectMapper;
  }

  @Override
  public <T> List<String> convert(PgmqMessageCreateRequest<List<T>> messageRequest) {
    return messageRequest.payload()
        .stream()
        .map(this::convert)
        .toList();
  }

  @Override
  public <T> String convert(T object) {
    try {
      return objectMapper.writeValueAsString(object);
    } catch (JsonProcessingException ex) {
      throw new PgmqMessageConverterException("Failed to convert object to JSON string", ex);
    }
  }

  @Override
  public <T> T backward(String payload, Class<T> clazz) {
    try {
      return objectMapper.readValue(payload, clazz);
    } catch (JsonProcessingException ex) {
      throw new PgmqMessageConverterException("Failed to convert JSON string to object", ex);
    }
  }

  @Override
  public <T> List<T> backward(List<String> payload, Class<T> clazz) {
    return payload.stream()
        .map(message -> this.backward(message, clazz))
        .toList();
  }
}
