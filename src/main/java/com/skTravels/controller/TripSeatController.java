package com.skTravels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.security.CustomUserDetails;
import com.skTravels.servicesImpl.TripSeatService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripSeatController {

    private final TripSeatService tripSeatService;

    /**
     * ✅ LOCK SEAT
     * User selects seat before booking/payment
     */
    @PostMapping("/lock")
    public ResponseEntity<?> lockSeat(
            @RequestParam Long tripId,
            @RequestParam String seatNumber,
            Authentication authentication) {

        CustomUserDetails user =
                (CustomUserDetails) authentication.getPrincipal();

        tripSeatService.lockSeat(
                tripId,
                seatNumber,
                user.getId()
        );

        return ResponseEntity.ok("Seat locked successfully");
    }


    /**
     * ✅ CONFIRM SEAT (used internally after payment)
     */
    @PostMapping("/confirm")
    public ResponseEntity<?> confirmSeat(
            @RequestParam Long tripId,
            @RequestParam String seatNumber) {

        tripSeatService.confirmSeat(tripId, seatNumber);

        return ResponseEntity.ok("Seat booked successfully");
    }


    /**
     * ✅ GET ALL SEATS OF A TRIP
     * Used for frontend live seat layout
     */
    @GetMapping("/{tripId}")
    public ResponseEntity<?> getSeatsByTrip(
            @PathVariable Long tripId) {

        return ResponseEntity.ok(
                tripSeatService.getSeatsByTrip(tripId)
        );
    }
}
