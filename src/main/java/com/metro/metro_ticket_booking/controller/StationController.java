package com.metro.metro_ticket_booking.controller;

import com.metro.metro_ticket_booking.service.StationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getStations() {

        return ResponseEntity.ok(
                stationService.getStations()
        );
    }
}