package com.zjgsu.course.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {
  @Id
  private String eventId;
  @Column(nullable = false, length = 4096)
  private String payload;
  @Column(nullable = false)
  private LocalDateTime createdAt;
  @Column(nullable = false)
  private LocalDateTime nextAttempt;
  private LocalDateTime sentAt;
  private int attempts;
  @Column(length = 512)
  private String lastError;

  protected OutboxEvent() {}
  public OutboxEvent(String eventId, String payload) {
    this.eventId = eventId;
    this.payload = payload;
    this.createdAt = LocalDateTime.now();
    this.nextAttempt = this.createdAt;
  }
  public String getEventId() { return eventId; }
  public String getPayload() { return payload; }
  public LocalDateTime getSentAt() { return sentAt; }
  public int getAttempts() { return attempts; }
  public String getLastError() { return lastError; }

  public void markSent() {
    sentAt = LocalDateTime.now();
    lastError = null;
  }
  public void retry(String error) {
    attempts++;
    nextAttempt = LocalDateTime.now().plusSeconds(5);
    lastError = error == null ? "send failed" : error.substring(0, Math.min(error.length(), 512));
  }
}
