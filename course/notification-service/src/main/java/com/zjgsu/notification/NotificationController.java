package com.zjgsu.notification;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
  private final NotificationRepository notifications;
  public NotificationController(NotificationRepository notifications) { this.notifications = notifications; }

  @GetMapping("/student/{ownerId}")
  public List<Notification> find(@PathVariable String ownerId,
      @RequestHeader(value = "X-Student-Id", required = false) String caller,
      @RequestHeader(value = "X-User-Role", required = false) String role) {
    if (!"ADMIN".equals(role) && (caller == null || !caller.equals(ownerId))) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    return notifications.findByOwnerId(ownerId);
  }
}
