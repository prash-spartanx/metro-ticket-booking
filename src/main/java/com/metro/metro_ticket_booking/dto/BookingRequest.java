package com.metro.metro_ticket_booking.dto;

import jakarta.validation.constraints.NotBlank;

public record BookingRequest(

        @NotBlank(message = "Source station is required")
        String sourceStation,

        @NotBlank(message = "Destination station is required")
        String destinationStation

) {
}