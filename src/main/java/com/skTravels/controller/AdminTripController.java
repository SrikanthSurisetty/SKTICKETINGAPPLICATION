package com.skTravels.controller;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.TripResponse;
import com.skTravels.entity.Trip;
import com.skTravels.servicesImpl.TripService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/trips")
@RequiredArgsConstructor
public class AdminTripController {

    private final TripService tripService;

    @PostMapping("/create")
    public ResponseEntity<TripResponse> createTrip(
            @RequestParam Long busId,
            @RequestParam Long routeId,
            @RequestParam String date,
            @RequestParam String departureTime,
            @RequestParam double baseFare) {

        // 1. Create the trip using the service
        Trip trip = tripService.createTrip(
                busId,
                routeId,
                LocalDate.parse(date),
                LocalTime.parse(departureTime),
                baseFare
        );

        // 2. Manually map to TripResponse to avoid the "pipe" format mess
        TripResponse response = TripResponse.builder()
                .tripId(trip.getId())
                .busNumber(trip.getBus().getBusNumber())
                .busName(trip.getBus().getBusName())
                .source(trip.getRoute().getSource())
                .destination(trip.getRoute().getDestination())
                .journeyDate(trip.getJourneyDate())
                .baseFare(trip.getBaseFare())
                .build();

        return ResponseEntity.ok(response);
    }
}