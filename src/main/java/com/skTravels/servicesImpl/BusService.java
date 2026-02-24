package com.skTravels.servicesImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skTravels.entity.Bus;
import com.skTravels.entity.BusSeat;
import com.skTravels.repository.BusRepository;
import com.skTravels.repository.BusSeatRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BusService {
	
	private final BusRepository busRepository;
    private final BusSeatRepository busSeatRepository;
    // ADMIN creates bus
    @Transactional
    public Bus createBus(Bus bus) {
        // 1. Check for duplicates
        if (busRepository.existsByBusNumber(bus.getBusNumber())) {
            throw new RuntimeException("Bus number already exists");
        }

        // 2. Save the Bus entity first
        Bus savedBus = busRepository.save(bus);

        // 3. AUTO-GENERATE PHYSICAL SEATS
        // This ensures your bus_seat table is never empty
        for (int i = 1; i <= savedBus.getTotalSeats(); i++) {
            BusSeat seat = new BusSeat();
            seat.setBus(savedBus);
            seat.setSeatNumber("S" + i); // Default numbering
            seat.setSeatType(savedBus.getSeatType());
            seat.setWindowSeat(i % 2 != 0); // Simple logic for window seats
            busSeatRepository.save(seat);
        }

        return savedBus;
    }

    // list all buses
    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    // deactivate bus
    public void deactivateBus(Long id) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        bus.setActive(false);
        busRepository.save(bus);
    }
}
