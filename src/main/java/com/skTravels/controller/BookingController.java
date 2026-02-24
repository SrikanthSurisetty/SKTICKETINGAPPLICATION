package com.skTravels.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.BookingResponse;
import com.skTravels.Dto.CreateBookingRequest;
import com.skTravels.entity.Booking;
import com.skTravels.security.CustomUserDetails;
import com.skTravels.servicesImpl.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * ✅ CREATE BOOKING
     * Seats must already be LOCKED
     */
    @PostMapping("/create")
    public ResponseEntity<?> createBooking(@RequestBody CreateBookingRequest request, Authentication auth) {
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        
        // Create the booking
        Booking booking = bookingService.createBooking(userDetails.getId(), request);
        
        // Return a clean DTO to avoid Hibernate Proxy/ByteBuddy errors
        BookingResponse response = bookingService.getBookingDetails(booking.getPnrNumber());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/ticket/{pnr}")
    public ResponseEntity<BookingResponse> getTicket(@PathVariable String pnr) {
        return ResponseEntity.ok(bookingService.getBookingDetails(pnr));
    }

    /**
     * ✅ GET LOGGED USER BOOKINGS
     */
    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {

        CustomUserDetails user =
                (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                bookingService.getBookingsByUser(user.getId())
        );
    }

    /**
     * ✅ GET BOOKING DETAILS
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                bookingService.getBookingById(bookingId)
        );
    }
}
