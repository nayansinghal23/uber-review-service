package com.example.uberreviewservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String RIDE_EVENTS_EXCHANGE = "uber.ride.events";
    public static final String REVIEW_QUEUE = "review.ride-completed";
    public static final String RIDE_COMPLETED_ROUTING_KEY = "ride.completed";

    @Bean
    public DirectExchange rideEventsExchange() {
        return new DirectExchange(RIDE_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue reviewQueue() {
        return QueueBuilder.durable(REVIEW_QUEUE).build();
    }

    @Bean
    public Binding reviewBinding(Queue reviewQueue, DirectExchange rideEventsExchange) {
        return BindingBuilder
                .bind(reviewQueue)
                .to(rideEventsExchange)
                .with(RIDE_COMPLETED_ROUTING_KEY);
    }
}