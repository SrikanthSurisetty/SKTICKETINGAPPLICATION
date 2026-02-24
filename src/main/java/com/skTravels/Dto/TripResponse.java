package com.skTravels.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TripResponse {
    private Long tripId;
    private String busNumber;
    private String busName;
    private String source;
    private String destination;
    private LocalDate journeyDate;
    private BigDecimal baseFare;
}
