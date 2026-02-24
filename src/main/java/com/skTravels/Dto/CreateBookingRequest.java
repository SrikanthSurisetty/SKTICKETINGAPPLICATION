package com.skTravels.Dto;

import java.util.List;

import lombok.Data;

@Data
public class CreateBookingRequest {
    private Long tripId;
    private List<String> seatNumbers;
    // In Phase 3, you can add passengerDetails list here
}