package com.metro.metro_ticket_booking.controller;

import com.metro.metro_ticket_booking.dto.BookingRequest;
import com.metro.metro_ticket_booking.dto.TicketResponse;
import com.metro.metro_ticket_booking.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Book a ticket
    @PostMapping
    public ResponseEntity<TicketResponse> bookTicket(
            @Valid @RequestBody BookingRequest request) {

        TicketResponse response = ticketService.bookTicket(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Validate ticket entry
    @PostMapping("/{id}/entry")
    public ResponseEntity<String> enterStation(
            @PathVariable String id) {

        ticketService.validateEntry(id);

        return ResponseEntity.ok("Entry successful");
    }

    // Validate ticket exit
    @PostMapping("/{id}/exit")
    public ResponseEntity<String> exitStation(
            @PathVariable String id) {

        ticketService.validateExit(id);

        return ResponseEntity.ok("Exit successful");
    }
}