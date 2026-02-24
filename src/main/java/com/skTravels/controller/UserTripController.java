package com.skTravels.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.TripResponse;
import com.skTravels.entity.Trip;
import com.skTravels.servicesImpl.TripService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user/trips")
@RequiredArgsConstructor
public class UserTripController {

    private final TripService tripService;

    @GetMapping("/search")
    public ResponseEntity<List<TripResponse>> searchTrips(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date) {

        return ResponseEntity.ok(
                tripService.searchTrips(
                        source,
                        destination,
                        LocalDate.parse(date)
                )
        );
    }
}
