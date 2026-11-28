package com.example.uberreviewservice.listener;

import com.example.uberentityservice.models.Booking;
import com.example.uberreviewservice.config.RabbitMQConfig;
import com.example.uberreviewservice.dtos.RideCompletedEventDTO;
import com.example.uberreviewservice.repositories.BookingRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class RideCompletedListener {
    private final ObjectMapper objectMapper;
    private final BookingRepository bookingRepository;

    public RideCompletedListener(ObjectMapper objectMapper, BookingRepository bookingRepository) {
        this.objectMapper = objectMapper;
        this.bookingRepository = bookingRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.REVIEW_QUEUE)
    public void handleRideCompleted(Message message) throws Exception {
        RideCompletedEventDTO event = objectMapper.readValue(
                message.getBody(),
                RideCompletedEventDTO.class
        );

        Booking booking = bookingRepository.findById(event.bookingId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking not found: " + event.bookingId()
                ));

        if (!booking.getPassenger().getId().equals(event.passengerId()) || !booking.getDriver().getId().equals(event.driverId())) {
            throw new IllegalArgumentException(
                    "Ride-completed event IDs do not match booking " + event.bookingId()
            );
        }

        System.out.println("Verified completed booking: " + booking.getId());
    }
}