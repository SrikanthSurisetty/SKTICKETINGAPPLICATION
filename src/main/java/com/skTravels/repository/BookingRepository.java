package com.skTravels.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skTravels.entity.Booking;
import com.skTravels.entity.Users;
import com.skTravels.enums.BookingStatus;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

 // This fixes the "findbypnr method not existed" error
    Optional<Booking> findByPnrNumber(String pnrNumber);

	List<Booking> findByStatusAndBookingTimeBefore(BookingStatus pending, LocalDateTime cutoff);
	
	Optional<Booking> findByRazorpayOrderId(String razorpayOrderId);
	
}
