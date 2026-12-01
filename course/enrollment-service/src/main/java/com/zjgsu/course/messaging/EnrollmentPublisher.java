package com.zjgsu.course.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EnrollmentPublisher {
  private static final Logger log = LoggerFactory.getLogger(EnrollmentPublisher.class);
  private final RabbitTemplate rabbit;
  private final JsonMapper json;

  public EnrollmentPublisher(RabbitTemplate rabbit, JsonMapper json) {
    this.rabbit = rabbit;
    this.json = json;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void publish(EnrollmentCreated event) {
    try {
      rabbit.convertAndSend("enrollment.exchange", "enrollment.created", json.writeValueAsString(event));
      log.info("Sent EnrollmentCreated event {}", event.eventId());
    } catch (RuntimeException ex) {
      log.error("Could not send EnrollmentCreated event {}", event.eventId(), ex);
    }
  }
}
