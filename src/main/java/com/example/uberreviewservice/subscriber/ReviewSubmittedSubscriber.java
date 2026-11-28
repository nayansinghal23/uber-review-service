package com.example.uberreviewservice.subscriber;

import com.example.uberentityservice.models.Booking;
import com.example.uberentityservice.models.Driver;
import com.example.uberentityservice.models.Review;
import com.example.uberreviewservice.config.RabbitMQConfig;
import com.example.uberreviewservice.dtos.ReviewSubmittedEventDTO;
import com.example.uberreviewservice.repositories.BookingRepository;
import com.example.uberreviewservice.repositories.DriverRepository;
import com.example.uberreviewservice.repositories.ReviewRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.amqp.core.Message;
import tools.jackson.databind.ObjectMapper;

@Component
public class ReviewSubmittedSubscriber {
    private final ObjectMapper objectMapper;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final DriverRepository driverRepository;

    public ReviewSubmittedSubscriber(
            ObjectMapper objectMapper,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository,
            DriverRepository driverRepository
    ) {
        this.objectMapper = objectMapper;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.driverRepository = driverRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.REVIEW_SUBMITTED_QUEUE)
    @Transactional
    public void handleReviewSubmitted(Message message) throws Exception {
        ReviewSubmittedEventDTO event =
                objectMapper.readValue(message.getBody(), ReviewSubmittedEventDTO.class);

        // Prevent duplicate reviews if RabbitMQ redelivers the event
        if (reviewRepository.existsByBookingId(event.bookingId())) {
            return;
        }

        Booking booking = bookingRepository.findById(event.bookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        // Ensure the event matches the booking
        if (!booking.getPassenger().getId().equals(event.passengerId())
                || !booking.getDriver().getId().equals(event.driverId())) {
            throw new IllegalArgumentException("Review event does not match booking");
        }

        Review review = Review.builder()
                .content(event.content())
                .rating(event.rating())
                .booking(booking)
                .build();

        reviewRepository.save(review);

        Driver driver = driverRepository.findById(event.driverId())
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));

        Double averageRating =
                reviewRepository.findAverageRatingByDriverId(event.driverId());

        driver.setRating(averageRating);
        driverRepository.save(driver);
    }
}