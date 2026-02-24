package com.skTravels.scheduler;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.skTravels.entity.TripSeat;
import com.skTravels.enums.SeatStatus;
import com.skTravels.repository.TripSeatRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SeatLockScheduler {

    private final TripSeatRepository tripSeatRepository;

    // Runs every 60 seconds
    @Scheduled(fixedRate = 60000)
    public void releaseExpiredLocks() {

        List<TripSeat> expiredSeats =
                tripSeatRepository.findExpiredLockedSeats();

        if (expiredSeats.isEmpty()) {
            return;
        }

        for (TripSeat seat : expiredSeats) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setLockedByUserId(null);
            seat.setLockExpiryTime(null);
        }

        tripSeatRepository.saveAll(expiredSeats);

        System.out.println("Released seats: " + expiredSeats.size());
    }
}