package com.skTravels.servicesImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skTravels.entity.Bus;
import com.skTravels.entity.BusSeat;
import com.skTravels.repository.BusSeatRepository;

@Service
public class SeatService {

    @Autowired
    private BusSeatRepository busSeatRepository;

    public void generateSeatsForBus(Bus bus, int totalSeats) {

        char row = 'A';

        for(int i = 1; i <= totalSeats; i++) {

            BusSeat seat = new BusSeat();
            seat.setBus(bus);
            seat.setSeatNumber(row + String.valueOf(i));
            seat.setSeatType("SEATER");
            seat.setWindowSeat(i % 2 == 0);

            busSeatRepository.save(seat);

            if(i % 4 == 0) {
                row++;
            }
        }
    }
}
