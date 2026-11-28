package com.example.uberreviewservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String REVIEW_EVENTS_EXCHANGE = "uber.review.events";
    public static final String REVIEW_SUBMITTED_QUEUE = "review.submitted";
    public static final String REVIEW_SUBMITTED_ROUTING_KEY = "review.submitted";

    @Bean
    public DirectExchange reviewEventsExchange() {
        return new DirectExchange(REVIEW_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue reviewSubmittedQueue() {
        return QueueBuilder.durable(REVIEW_SUBMITTED_QUEUE).build();
    }

    @Bean
    public Binding reviewSubmittedBinding(
            Queue reviewSubmittedQueue,
            DirectExchange reviewEventsExchange
    ) {
        return BindingBuilder
                .bind(reviewSubmittedQueue)
                .to(reviewEventsExchange)
                .with(REVIEW_SUBMITTED_ROUTING_KEY);
    }
}