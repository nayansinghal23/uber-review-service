package com.example.uberreviewservice.publisher;

import com.example.uberentityservice.enums.BookingStatus;
import com.example.uberentityservice.models.Booking;
import com.example.uberreviewservice.config.RabbitMQConfig;
import com.example.uberreviewservice.dtos.CreateReviewDTO;
import com.example.uberreviewservice.dtos.ReviewSubmittedEventDTO;
import com.example.uberreviewservice.repositories.BookingRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class ReviewEventPublisher {
    private final BookingRepository bookingRepository;
    private final RabbitTemplate rabbitTemplate;

    public ReviewEventPublisher(
            BookingRepository bookingRepository,
            RabbitTemplate rabbitTemplate
    ) {
        this.bookingRepository = bookingRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishReview(CreateReviewDTO dto) {
        Booking booking = bookingRepository.findById(dto.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (booking.getDriver() == null) {
            throw new IllegalArgumentException("Driver not found");
        }

        if (booking.getPassenger() == null) {
            throw new IllegalArgumentException("Passenger not found");
        }

        if (booking.getBookingStatus() != BookingStatus.COMPLETED) {
            throw new IllegalArgumentException("Booking isn't completed yet.");
        }

        ReviewSubmittedEventDTO event = new ReviewSubmittedEventDTO(
                booking.getId(),
                booking.getPassenger().getId(),
                booking.getDriver().getId(),
                dto.getContent(),
                dto.getRating()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.REVIEW_EVENTS_EXCHANGE,
                RabbitMQConfig.REVIEW_SUBMITTED_ROUTING_KEY,
                event
        );
    }
}