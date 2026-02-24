package com.skTravels.entity;

import java.time.LocalDateTime;

import com.skTravels.enums.Gender;
import com.skTravels.enums.SeatStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
@Table(name = "trip_seats")
public class TripSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatStatus status; // AVAILABLE, LOCKED, BOOKED

    private Long lockedByUserId;

    private LocalDateTime lockExpiryTime;
    
    @Version
    private Long version; // Critical for preventing double booking

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    @ToString.Exclude
    private Trip trip;
    
    @Enumerated(EnumType.STRING)
    private Gender occupiedByGender; // Adds MALE, FEMALE, or NULL if empty
}