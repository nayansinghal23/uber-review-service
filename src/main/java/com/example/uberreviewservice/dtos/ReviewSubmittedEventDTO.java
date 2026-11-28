package com.example.uberreviewservice.dtos;

public record ReviewSubmittedEventDTO(
        Long bookingId,
        Long passengerId,
        Long driverId,
        String content,
        Double rating
) {}