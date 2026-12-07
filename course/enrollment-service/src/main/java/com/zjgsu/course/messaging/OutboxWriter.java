package com.zjgsu.course.messaging;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OutboxWriter {
  private final OutboxRepository events;
  private final JsonMapper json;

  public OutboxWriter(OutboxRepository events, JsonMapper json) {
    this.events = events;
    this.json = json;
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public void enqueue(String eventId, Object event) {
    events.save(new OutboxEvent(eventId, json.writeValueAsString(event)));
  }
}
