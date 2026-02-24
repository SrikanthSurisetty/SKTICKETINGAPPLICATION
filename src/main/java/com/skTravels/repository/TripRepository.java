package com.skTravels.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skTravels.entity.Trip;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
	
	boolean existsByBusIdAndRouteIdAndJourneyDateAndDepartureTime(
            Long busId,
            Long routeId,
            LocalDate journeyDate,
            LocalTime departureTime
    );

    List<Trip> findByRouteSourceAndRouteDestinationAndJourneyDate(
            String source,
            String destination,
            LocalDate journeyDate
    );
}
