package com.metro.metro_ticket_booking.service;

import com.metro.metro_ticket_booking.dto.BookingRequest;
import com.metro.metro_ticket_booking.dto.TicketResponse;
import com.metro.metro_ticket_booking.entity.Ticket;
import com.metro.metro_ticket_booking.repository.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    private final StationService stationService;

    public TicketService(
            TicketRepository ticketRepository,
            StationService stationService) {

        this.ticketRepository = ticketRepository;
        this.stationService = stationService;
    }


    @Transactional
    public TicketResponse bookTicket(BookingRequest request) {

        String source = request.sourceStation();

        String destination = request.destinationStation();

        // Validate source station
        if (!stationService.stationExists(source)) {

            throw new IllegalArgumentException(
                    "Invalid source station"
            );
        }

        // Validate destination station
        if (!stationService.stationExists(destination)) {

            throw new IllegalArgumentException(
                    "destination is not there in the list of stations"
            );
        }

        // Source and destination cannot be same
        if (source.equals(destination)) {

            throw new IllegalArgumentException(
                    "Source and destination cannot be same"
            );
        }


        int fare = stationService.calculateFare(
                source,
                destination
        );


        Instant now = Instant.now();

        // since expiry time is 18 hours from the time of booking
        Instant expiry = now.plus(18, ChronoUnit.HOURS);


        Ticket ticket = new Ticket();

        ticket.setSourceStation(source);

        ticket.setDestinationStation(destination);

        ticket.setFare(fare);

        ticket.setCreatedAt(Date.from(now));

        ticket.setExpiresAt(Date.from(expiry));

        ticket.setEntryUsed(false);

        ticket.setExitUsed(false);

        // Save ticket in database
        Ticket savedTicket = ticketRepository.save(ticket);

        // Return response
        return new TicketResponse(
                savedTicket.getId(),
                savedTicket.getSourceStation(),
                savedTicket.getDestinationStation(),
                savedTicket.getFare(),
                savedTicket.getExpiresAt()
        );
    }


    @Transactional
    public void validateEntry(String ticketId) {

        Ticket ticket = getTicket(ticketId);

        // lets checkk if ticket is expired or not
        checkExpiry(ticket);


        if (ticket.isEntryUsed()) {

            throw new IllegalStateException(
                    "Ticket has already been used for entry"
            );
        }

        // this wont happen but still
        if (ticket.isExitUsed()) {

            throw new IllegalStateException(
                    "Ticket has already been consumed"
            );
        }


        ticket.setEntryUsed(true);

        ticketRepository.save(ticket);
    }




    @Transactional
    public void validateExit(String ticketId) {

        Ticket ticket = getTicket(ticketId);


        checkExpiry(ticket);

        // if entry is not used, then exit cannot be used
        if (!ticket.isEntryUsed()) {

            throw new IllegalStateException(
                    "Entry must be completed before exit"
            );
        }

        // Exit already used
        if (ticket.isExitUsed()) {

            throw new IllegalStateException(
                    "Ticket has already been used for exit"
            );
        }

        // Mark exit as used
        ticket.setExitUsed(true);

        ticketRepository.save(ticket);
    }


    // =========================
    // FIND TICKET
    // =========================

    private Ticket getTicket(String ticketId) {

        UUID uuid;

        try {

            uuid = UUID.fromString(ticketId);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid ticket ID"
            );
        }

        return ticketRepository.findById(uuid)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Ticket not found"
                        )
                );
    }


    // =========================
    // CHECK EXPIRY
    // =========================

    private void checkExpiry(Ticket ticket) {

        Date currentTime = new Date();

        if (!currentTime.before(ticket.getExpiresAt())) {

            throw new IllegalStateException(
                    "Ticket has expired"
            );
        }
    }
}