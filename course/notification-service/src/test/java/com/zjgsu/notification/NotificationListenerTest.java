package com.zjgsu.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NotificationListenerTest {
  @Autowired NotificationListener listener;
  @Autowired NotificationRepository notifications;

  @Test
  void duplicateEventCreatesOnlyOneNotification() {
    String event = """
        {"eventId":"E1","type":"EnrollmentCreated","studentId":"S1","courseId":"C1","occurredAt":"2026-01-01T00:00:00Z"}
        """;
    listener.receive(event);
    listener.receive(event);
    assertEquals(1, notifications.count());
  }
}
