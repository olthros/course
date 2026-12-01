package com.zjgsu.course.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {
  @Bean DirectExchange enrollmentExchange() { return new DirectExchange("enrollment.exchange", true, false); }
  @Bean Queue notificationQueue() {
    return QueueBuilder.durable("enrollment.notification.queue")
        .deadLetterExchange("dlx.exchange").deadLetterRoutingKey("failed").build();
  }
  @Bean Binding enrollmentBinding() {
    return BindingBuilder.bind(notificationQueue()).to(enrollmentExchange()).with("enrollment.created");
  }
  @Bean DirectExchange deadExchange() { return new DirectExchange("dlx.exchange", true, false); }
  @Bean Queue deadQueue() { return QueueBuilder.durable("dlx.queue").build(); }
  @Bean Binding deadBinding() { return BindingBuilder.bind(deadQueue()).to(deadExchange()).with("failed"); }
}
