package com.skTravels.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private String pnr;
    private String customerName;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private List<String> seats;
    private BigDecimal totalAmount;
    private String status;
}
