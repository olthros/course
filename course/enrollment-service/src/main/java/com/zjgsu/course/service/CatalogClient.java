package com.zjgsu.course.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "catalog-service", fallbackFactory = CatalogFallbackFactory.class)
public interface CatalogClient {
  record CourseCapacity(int capacity, int enrolled) {}

  @GetMapping("/api/courses/{id}")
  CourseCapacity findById(@PathVariable("id") String id);
  @PostMapping("/api/courses/{id}/seats")
  void occupy(@PathVariable("id") String id);

  @DeleteMapping("/api/courses/{id}/seats")
  void release(@PathVariable("id") String id);
}
