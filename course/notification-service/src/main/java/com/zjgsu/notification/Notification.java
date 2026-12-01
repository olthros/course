package com.zjgsu.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class Notification {
  @Id
  private String eventId;
  @Column(nullable = false)
  private String ownerId;
  @Column(nullable = false, length = 512)
  private String message;

  protected Notification() {}
  public Notification(String eventId, String ownerId, String message) {
    this.eventId = eventId;
    this.ownerId = ownerId;
    this.message = message;
  }
  public String getEventId() { return eventId; }
  public String getOwnerId() { return ownerId; }
  public String getMessage() { return message; }
}
