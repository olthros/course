package com.zjgsu.course.messaging;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.zjgsu.course.repository.EnrollmentRepository;
import com.zjgsu.course.service.EnrollmentService;
import com.zjgsu.course.service.CatalogClient;
import com.zjgsu.course.service.StudentClient;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class OutboxTest {
  @Autowired OutboxWriter writer;
  @Autowired OutboxRepository events;
  @Autowired OutboxDelivery delivery;
  @Autowired PlatformTransactionManager transactions;
  @Autowired EnrollmentService enrollments;
  @Autowired EnrollmentRepository enrollmentRepository;
  @MockitoBean RabbitTemplate rabbit;
  @MockitoBean StudentClient students;
  @MockitoBean CatalogClient catalog;

  @BeforeEach
  void clear() { events.deleteAll(); enrollmentRepository.deleteAll(); }

  private void add(String id) {
    new TransactionTemplate(transactions).executeWithoutResult(status -> writer.enqueue(id, id));
  }

  @Test
  void eventRollsBackWithBusinessTransaction() {
    when(students.findById("S1")).thenReturn(Map.of("id", "S1"));
    assertThrows(IllegalStateException.class, () ->
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
          enrollments.enroll("S1", "C1");
          throw new IllegalStateException("simulate failure");
        }));
    assertEquals(0, events.count());
    assertEquals(0, enrollmentRepository.count());
  }

  @Test
  void confirmedEventIsMarkedSent() {
    add("confirmed");
    doAnswer(call -> {
      CorrelationData correlation = call.getArgument(3);
      correlation.getFuture().complete(new CorrelationData.Confirm(true, null));
      return null;
    }).when(rabbit).convertAndSend(anyString(), anyString(), any(Object.class), any(CorrelationData.class));
    delivery.sendOne();
    assertNotNull(events.findById("confirmed").orElseThrow().getSentAt());
  }

  @Test
  void failedPublishRemainsPendingForRetry() {
    add("failed");
    doThrow(new AmqpException("broker unavailable")).when(rabbit)
        .convertAndSend(anyString(), anyString(), any(Object.class), any(CorrelationData.class));
    delivery.sendOne();
    OutboxEvent event = events.findById("failed").orElseThrow();
    assertNull(event.getSentAt());
    assertEquals(1, event.getAttempts());
    assertEquals("broker unavailable", event.getLastError());
  }
}
