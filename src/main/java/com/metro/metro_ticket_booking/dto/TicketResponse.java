package com.metro.metro_ticket_booking.dto;

import java.util.UUID;
import java.util.Date;

public record TicketResponse(

        UUID ticketId,

        String sourceStation,

        String destinationStation,

        int fare,

        Date expiresAt

) {
}