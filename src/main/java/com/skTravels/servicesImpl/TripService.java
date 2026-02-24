package com.skTravels.servicesImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skTravels.Dto.TripResponse;
import com.skTravels.entity.Bus;
import com.skTravels.entity.Route;
import com.skTravels.entity.Trip;
import com.skTravels.enums.SeatStatus;
import com.skTravels.repository.BusRepository;
import com.skTravels.repository.RouteRepository;
import com.skTravels.repository.TripRepository;
import com.skTravels.repository.TripSeatRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TripService {
	
	private final TripSeatRepository tripSeatRepository;
    private final TripRepository tripRepository;
    private final TripSeatService tripSeatService;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;

    @Transactional
    public Trip createTrip(Long busId, Long routeId, LocalDate date, LocalTime departureTime, double baseFare) {
        Bus bus = busRepository.findById(busId).orElseThrow(() -> new RuntimeException("Bus not found"));
        Route route = routeRepository.findById(routeId).orElseThrow(() -> new RuntimeException("Route not found"));

        Trip trip = new Trip();
        trip.setBus(bus);
        trip.setRoute(route);
        trip.setJourneyDate(date);
        trip.setDepartureTime(departureTime);
        // Convert double to BigDecimal for the entity
        trip.setBaseFare(BigDecimal.valueOf(baseFare)); 

        LocalDateTime departureDateTime = LocalDateTime.of(date, departureTime);
        trip.setArrivalDateTime(departureDateTime.plusMinutes(route.getDurationMinutes()));

        Trip savedTrip = tripRepository.save(trip);
        tripSeatService.createSeatsForTrip(savedTrip);
        return savedTrip;
    }

    // This fixes "searchTrips is undefined"
    public List<TripResponse> searchTrips(String source, String destination, LocalDate date) {
        // 1. Fetch the raw trips from the database
        List<Trip> trips = tripRepository.findByRouteSourceAndRouteDestinationAndJourneyDate(source, destination, date);

        // 2. Map them to a DTO and calculate the Dynamic Price
        return trips.stream().map(trip -> {
            BigDecimal currentDynamicFare = calculateDynamicFare(trip); // Using the logic we built earlier
            
            return TripResponse.builder()
                    .tripId(trip.getId())
                    .busNumber(trip.getBus().getBusNumber())
                    .busName(trip.getBus().getBusName())
                    .source(trip.getRoute().getSource())
                    .destination(trip.getRoute().getDestination())
                    .journeyDate(trip.getJourneyDate())
                    .baseFare(currentDynamicFare) // Shows the dynamic price to the user
                    .build();
        }).collect(Collectors.toList());
    }
    
    public BigDecimal calculateDynamicFare(Trip trip) {
        BigDecimal finalFare = trip.getBaseFare();
        long daysUntilJourney = ChronoUnit.DAYS.between(LocalDate.now(), trip.getJourneyDate());
        
        // 1. Demand Based (Occupancy)
        long bookedCount = tripSeatRepository.countByTripIdAndStatus(trip.getId(), SeatStatus.BOOKED);
        double fillPercentage = (double) bookedCount / trip.getBus().getTotalSeats();

        if (fillPercentage > 0.85) {
            finalFare = finalFare.multiply(new BigDecimal("1.30")); // 30% hike for last few seats
        } else if (fillPercentage > 0.50) {
            finalFare = finalFare.multiply(new BigDecimal("1.15")); // 15% hike
        }

        // 2. Urgency Based (Days remaining)
        if (daysUntilJourney <= 1) {
            finalFare = finalFare.multiply(new BigDecimal("1.20")); // 20% "Last Minute" hike
        } else if (daysUntilJourney >= 30) {
            finalFare = finalFare.multiply(new BigDecimal("0.90")); // 10% "Early Bird" discount
        }

        return finalFare.setScale(2, RoundingMode.HALF_UP);
    }
}
