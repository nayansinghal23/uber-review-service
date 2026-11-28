package com.example.uberreviewservice.dtos;

public record RideCompletedEventDTO (
        Long bookingId,
        Long passengerId,
        Long driverId
) {}
