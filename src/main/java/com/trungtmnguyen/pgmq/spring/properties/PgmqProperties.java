package com.trungtmnguyen.pgmq.spring.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pgmq.client")
public class PgmqProperties {

  private int visibilityTimeoutInSeconds = 60;
  private int delayInSeconds = 0;
  private boolean autoEnablePgmqExtension = false;

  public int getVisibilityTimeoutInSeconds() {
    return visibilityTimeoutInSeconds;
  }

  public void setVisibilityTimeoutInSeconds(int visibilityTimeoutInSeconds) {
    this.visibilityTimeoutInSeconds = visibilityTimeoutInSeconds;
  }

  public int getDelayInSeconds() {
    return delayInSeconds;
  }

  public void setDelayInSeconds(int delayInSeconds) {
    this.delayInSeconds = delayInSeconds;
  }

  public boolean isAutoCreateExtension() {
    return autoEnablePgmqExtension;
  }

  public void setAutoCreateExtension(boolean autoEnablePgmqExtension) {
    this.autoEnablePgmqExtension = autoEnablePgmqExtension;
  }
}
