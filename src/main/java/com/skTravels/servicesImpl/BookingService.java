package com.skTravels.servicesImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.skTravels.Dto.BookingResponse;
import com.skTravels.Dto.CreateBookingRequest;
import com.skTravels.entity.Booking;
import com.skTravels.entity.BookingSeat;
import com.skTravels.entity.Trip;
import com.skTravels.entity.TripSeat;
import com.skTravels.entity.Users;
import com.skTravels.enums.BookingStatus;
import com.skTravels.enums.Gender;
import com.skTravels.enums.SeatStatus;
import com.skTravels.repository.BookingRepository;
import com.skTravels.repository.TripRepository;
import com.skTravels.repository.TripSeatRepository;
import com.skTravels.repository.UsersRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;
    private final TripRepository tripRepository;
    private final UsersRepository usersRepository;
    private final TripSeatRepository tripSeatRepository;

    @Transactional
    public Booking createBooking(Long userId, CreateBookingRequest request) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Trip trip = tripRepository.findById(request.getTripId())
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTrip(trip);
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingTime(LocalDateTime.now());
        booking.setPnrNumber("SKT" + System.currentTimeMillis() / 1000);

        List<BookingSeat> bookingSeats = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (String seatNumber : request.getSeatNumbers()) {
            // 1. Run the Gender Safety Check
            checkGenderSafety(trip.getId(), seatNumber, user.getGender());

            TripSeat tripSeat = tripSeatRepository.findByTripIdAndSeatNumber(trip.getId(), seatNumber)
                    .orElseThrow(() -> new RuntimeException("Seat not found"));

            // 2. Double-check lock status to prevent "Duplicate Entry" errors
            if (tripSeat.getStatus() == SeatStatus.BOOKED) {
                throw new RuntimeException("Seat " + seatNumber + " is already booked by someone else.");
            }

            // 3. Populate BookingSeat (Fixes NULL passenger_gender)
            BookingSeat bSeat = new BookingSeat();
            bSeat.setBooking(booking);
            bSeat.setTripSeat(tripSeat);
            bSeat.setPassengerName(user.getUsername());
            bSeat.setPassengerGender(user.getGender()); // 🔥 Fixes image_495d26.png
            bookingSeats.add(bSeat);

            totalAmount = totalAmount.add(trip.getBaseFare());
            
            // 4. Update TripSeat state
            tripSeat.setStatus(SeatStatus.BOOKED);
            tripSeat.setOccupiedByGender(user.getGender()); // 🔥 Essential for Safety Logic
            tripSeat.setLockExpiryTime(null);
            tripSeatRepository.save(tripSeat);
        }

        booking.setBookingSeats(bookingSeats);
        booking.setTotalAmount(totalAmount);

        return bookingRepository.save(booking); 
    }

    private void checkGenderSafety(Long tripId, String requestedSeat, Gender currentGender) {
        if (currentGender == Gender.MALE) {
            String neighborSeatNum = findNeighbor(requestedSeat);
            
            Optional<TripSeat> neighbor = tripSeatRepository.findByTripIdAndSeatNumber(tripId, neighborSeatNum);
            
            if (neighbor.isPresent()) {
                TripSeat neighborSeat = neighbor.get();
                // Check if neighbor is FEMALE and seat is NOT AVAILABLE
                if (neighborSeat.getOccupiedByGender() == Gender.FEMALE && 
                    neighborSeat.getStatus() != SeatStatus.AVAILABLE) {
                    throw new RuntimeException("Lady Safety Rule: This seat is reserved for ladies' safety.");
                }
            }
        }
    }

    private String findNeighbor(String seatNumber) {
        int num = Integer.parseInt(seatNumber.replaceAll("\\D", ""));
        return "S" + (num % 2 == 0 ? num - 1 : num + 1);
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void releaseUnpaidSeats() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(10);
        List<Booking> unpaid = bookingRepository.findByStatusAndBookingTimeBefore(BookingStatus.PENDING, cutoff);

        for (Booking b : unpaid) {
            b.setStatus(BookingStatus.CANCELLED);
            for (BookingSeat bs : b.getBookingSeats()) {
                TripSeat ts = bs.getTripSeat();
                ts.setStatus(SeatStatus.AVAILABLE); 
                ts.setLockedByUserId(null);
                ts.setOccupiedByGender(null); // 🔥 Reset gender so seat is truly free
                tripSeatRepository.save(ts);
            }
            bookingRepository.save(b);
        }
    }

    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId).orElseThrow(() -> new RuntimeException("Booking not found"));
    }
    
    public BookingResponse getBookingDetails(String pnr) {
        Booking booking = bookingRepository.findByPnrNumber(pnr)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        return BookingResponse.builder()
                .pnr(booking.getPnrNumber())
                .customerName(booking.getUser().getUsername())
                .source(booking.getTrip().getRoute().getSource())
                .destination(booking.getTrip().getRoute().getDestination())
                .travelDate(booking.getTrip().getJourneyDate())
                .seats(booking.getBookingSeats().stream()
                        .map(s -> s.getTripSeat().getSeatNumber())
                        .toList())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus().name())
                .build();
    }
}
