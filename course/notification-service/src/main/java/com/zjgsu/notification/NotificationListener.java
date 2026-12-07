package com.zjgsu.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificationListener {
  private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
  private final NotificationService notifications;
  private final JsonMapper json;

  public NotificationListener(NotificationService notifications, JsonMapper json) {
    this.notifications = notifications;
    this.json = json;
  }

  @RabbitListener(queues = "enrollment.notification.queue")
  public void receive(String payload) {
    Event event = json.readValue(payload, Event.class);
    if (event.eventId() == null || event.eventId().isBlank()
        || event.studentId() == null || event.studentId().isBlank()
        || event.courseId() == null || event.courseId().isBlank()) {
      throw new IllegalArgumentException("eventId, studentId and courseId are required");
    }
    try {
      notifications.store(event.eventId(), event.studentId(), "Enrolled in course " + event.courseId());
      log.info("Processed event {}", event.eventId());
    } catch (RuntimeException failure) {
      if (!notifications.exists(event.eventId())) throw failure;
      log.info("Ignoring duplicate event {}", event.eventId());
    }
  }

  public record Event(String eventId, String type, String studentId, String courseId, String occurredAt) {}
}
