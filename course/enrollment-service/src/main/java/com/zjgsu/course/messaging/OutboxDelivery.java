package com.zjgsu.course.messaging;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxDelivery {
  private static final Logger log = LoggerFactory.getLogger(OutboxDelivery.class);
  private final OutboxRepository events;
  private final RabbitTemplate rabbit;

  public OutboxDelivery(OutboxRepository events, RabbitTemplate rabbit) {
    this.events = events;
    this.rabbit = rabbit;
  }

  @Transactional
  public void sendOne() {
    var pending = events.findPending(LocalDateTime.now(), PageRequest.of(0, 1));
    if (pending.isEmpty()) return;
    OutboxEvent event = pending.getFirst();
    try {
      var correlation = new CorrelationData(event.getEventId());
      rabbit.convertAndSend("enrollment.exchange", "enrollment.created", event.getPayload(), correlation);
      var confirmation = correlation.getFuture().get(5, TimeUnit.SECONDS);
      if (!confirmation.isAck() || correlation.getReturned() != null) {
        throw new IllegalStateException("Message rejected or returned: " + confirmation.getReason());
      }
      event.markSent();
      log.info("Outbox event {} confirmed", event.getEventId());
    } catch (Exception ex) {
      if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
      event.retry(ex.getMessage());
      log.warn("Outbox event {} will retry: {}", event.getEventId(), ex.toString());
    }
  }
}
