package com.skTravels.servicesImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skTravels.Dto.SeatResponse;
import com.skTravels.entity.BusSeat;
import com.skTravels.entity.Trip;
import com.skTravels.entity.TripSeat;
import com.skTravels.enums.SeatStatus;
import com.skTravels.repository.BusSeatRepository;
import com.skTravels.repository.TripSeatRepository;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TripSeatService {

    private final TripSeatRepository tripSeatRepository;
    private final BusSeatRepository busSeatRepository;

    public void createSeatsForTrip(Trip trip) {
        // Fetch the actual physical layout of the bus
        List<BusSeat> physicalSeats = busSeatRepository.findByBusId(trip.getBus().getId());

        for (BusSeat physicalSeat : physicalSeats) {
            TripSeat tripSeat = new TripSeat();
            tripSeat.setTrip(trip);
            tripSeat.setSeatNumber(physicalSeat.getSeatNumber()); // Use actual layout (A1, B1, etc.)
            tripSeat.setStatus(SeatStatus.AVAILABLE);
            tripSeatRepository.save(tripSeat);
        }
    }

    public void lockSeat(Long tripId, String seatNumber, Long userId) {
        // PESSIMISTIC_WRITE prevents other threads from even reading this row
        TripSeat seat = tripSeatRepository.findSeatForUpdate(tripId, seatNumber)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        LocalDateTime now = LocalDateTime.now();

        // 1. If already booked, block
        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new RuntimeException("Seat already booked");
        }

        // 2. Check if it's currently locked by someone else
        if (seat.getStatus() == SeatStatus.LOCKED && 
            seat.getLockExpiryTime() != null && 
            seat.getLockExpiryTime().isAfter(now) &&
            !seat.getLockedByUserId().equals(userId)) {
            throw new RuntimeException("Seat is currently held by another customer");
        }

        // 3. Apply/Refresh Lock (5 minutes)
        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockedByUserId(userId);
        seat.setLockExpiryTime(now.plusMinutes(5));
        tripSeatRepository.save(seat);
    }
    
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByTrip(Long tripId) {
        return tripSeatRepository.findByTripId(tripId).stream()
                .map(seat -> new SeatResponse(seat.getSeatNumber(), seat.getStatus().name()))
                .toList();
    }

    // This fixes "confirmSeat is undefined"
    public void confirmSeat(Long tripId, String seatNumber) {
        TripSeat seat = tripSeatRepository.findSeatForUpdate(tripId, seatNumber)
                .orElseThrow(() -> new RuntimeException("Seat not found"));
        seat.setStatus(SeatStatus.BOOKED);
        seat.setLockExpiryTime(null);
        tripSeatRepository.save(seat);
    }
}                                                            