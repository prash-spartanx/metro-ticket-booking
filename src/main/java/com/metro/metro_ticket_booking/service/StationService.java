package com.metro.metro_ticket_booking.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class StationService {

    private final Map<String, Integer> stationPrices = new HashMap<>();

    private final ObjectMapper objectMapper;

    public StationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        loadStations();
    }

    private void loadStations() {

        try {
            ClassPathResource resource =
                    new ClassPathResource("stations.json");

            JsonNode root = objectMapper.readTree(resource.getInputStream());

            JsonNode stations = root.path("stations");


            stations.fields().forEachRemaining(entry -> {

                String stationName = entry.getKey();

                int price = entry.getValue()
                        .get("price")
                        .asInt();

                stationPrices.put(stationName, price);
            });

            System.out.println(
                    "Loaded " + stationPrices.size() + " stations"
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Json loading failed", e
            );
        }
    }

    // Return all stations to frontend
    public Map<String, Object> getStations() {

        Map<String, Object> response = new HashMap<>();

        response.put("stations", stationPrices);

        return response;
    }

    // Check whether station exists
    public boolean stationExists(String stationName) {

        return stationPrices.containsKey(stationName);
    }

    // Get price of a station
    public int getStationPrice(String stationName) {

        Integer price = stationPrices.get(stationName);

        if (price == null) {
            throw new IllegalArgumentException(
                    "Invalid station: " + stationName
            );
        }

        return price;
    }

    // Calculate ticket fare
    public int calculateFare(
            String sourceStation,
            String destinationStation) {

        int sourcePrice = getStationPrice(sourceStation);

        int destinationPrice = getStationPrice(destinationStation);

        return Math.abs(sourcePrice - destinationPrice);
    }
}