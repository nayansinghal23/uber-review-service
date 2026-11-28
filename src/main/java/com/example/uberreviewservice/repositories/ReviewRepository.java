package com.example.uberreviewservice.repositories;

import com.example.uberentityservice.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByBookingId(Long bookingId);

    @Query("""
        SELECT AVG(r.rating) FROM Review r WHERE r.booking.driver.id = :driverId
    """)
    Double findAverageRatingByDriverId(@Param("driverId") Long driverId);
}
