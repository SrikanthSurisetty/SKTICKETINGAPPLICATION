package com.skTravels.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skTravels.entity.TripSeat;
import com.skTravels.enums.SeatStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface TripSeatRepository extends JpaRepository<TripSeat, Long> {
	
	Optional<TripSeat> findByTripIdAndSeatNumber(
            Long tripId,
            String seatNumber
    );

	
    List<TripSeat> findByTripId(Long tripId);

    @Query("""
		       SELECT s FROM TripSeat s
		       WHERE s.status = 'LOCKED'
		       AND s.lockExpiryTime < CURRENT_TIMESTAMP
		       """)
	List<TripSeat> findExpiredLockedSeats();
    
    // 🔒 LOCK ROW IN DATABASE (Prevents double booking)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ts
        FROM TripSeat ts
        WHERE ts.trip.id = :tripId
        AND ts.seatNumber = :seatNumber
    """)
    Optional<TripSeat> findSeatForUpdate(
            @Param("tripId") Long tripId,
            @Param("seatNumber") String seatNumber
    );


	long countByTripIdAndStatus(Long id, SeatStatus booked);
}
