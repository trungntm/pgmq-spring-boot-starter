package com.trungtmnguyen.pgmq.spring.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trungtmnguyen.pgmq.core.template.PgmqTemplate;
import com.trungtmnguyen.pgmq.core.converter.PgmqMessageConverter;
import com.trungtmnguyen.pgmq.core.converter.impl.PgmqMessageJacksonConverterImpl;
import com.trungtmnguyen.pgmq.core.template.impl.PgmqTemplateImpl;
import com.trungtmnguyen.pgmq.core.client.PgmqMessageClient;
import com.trungtmnguyen.pgmq.core.client.PgmqQueueClient;
import com.trungtmnguyen.pgmq.core.client.impl.PgmqMessageClientImpl;
import com.trungtmnguyen.pgmq.core.client.impl.PgmqQueueClientImpl;
import com.trungtmnguyen.pgmq.spring.properties.PgmqProperties;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcOperations;

@AutoConfiguration(after = {
    JacksonAutoConfiguration.class,
    DataSourceAutoConfiguration.class
})
@ConditionalOnBean(DataSource.class)
@EnableConfigurationProperties(PgmqProperties.class)
public class PgmqAutoConfiguration {

  @Bean("objectMapper")
  @ConditionalOnMissingBean(ObjectMapper.class)
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }

  @Bean("pgmqConverter")
  @ConditionalOnMissingBean(PgmqMessageConverter.class)
  public PgmqMessageConverter pgmqConverter(final ObjectMapper objectMapper) {
    return new PgmqMessageJacksonConverterImpl(objectMapper);
  }

  @Bean("pgmqQueueService")
  @ConditionalOnMissingBean(PgmqQueueClient.class)
  public PgmqQueueClient pgmqQueueService(final JdbcOperations jdbcOperations) {
    return new PgmqQueueClientImpl(jdbcOperations);
  }

  @Bean("pgmqMessageService")
  @ConditionalOnMissingBean(PgmqMessageClient.class)
  public PgmqMessageClient pgmqMessageService(final JdbcOperations jdbcOperations) {
    return new PgmqMessageClientImpl(jdbcOperations);
  }

  @Bean("pgmqTemplate")
  @ConditionalOnMissingBean(PgmqTemplate.class)
  public PgmqTemplate pgmqTemplate(final PgmqProperties pgmqProperties,
      final PgmqMessageConverter pgmqConverter,
      final PgmqQueueClient pgmqClient,
      final PgmqMessageClient pgmqMessageClient) {
    return new PgmqTemplateImpl(pgmqProperties, pgmqConverter, pgmqClient,
        pgmqMessageClient);
  }
}
