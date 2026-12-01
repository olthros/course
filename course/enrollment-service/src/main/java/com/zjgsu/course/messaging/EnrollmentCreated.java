package com.zjgsu.course.messaging;

public record EnrollmentCreated(String eventId, String type, String studentId,
    String courseId, String occurredAt) {}
