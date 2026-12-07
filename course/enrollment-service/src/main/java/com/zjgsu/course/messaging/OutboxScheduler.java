package com.zjgsu.course.messaging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Configuration
@EnableScheduling
class SchedulingConfig {}

@Component
@ConditionalOnProperty(name = "app.outbox.enabled", havingValue = "true", matchIfMissing = true)
class OutboxScheduler {
  private final OutboxDelivery delivery;
  OutboxScheduler(OutboxDelivery delivery) { this.delivery = delivery; }

  @Scheduled(fixedDelayString = "${app.outbox.interval-ms:3000}")
  public void sendPending() { delivery.sendOne(); }
}
