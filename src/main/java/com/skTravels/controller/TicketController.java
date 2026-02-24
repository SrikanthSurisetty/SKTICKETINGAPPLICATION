package com.skTravels.controller;




import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.entity.Booking;
import com.skTravels.repository.BookingRepository;
import com.skTravels.servicesImpl.TicketPdfService;

@RestController
@RequestMapping("/api/user/download")
public class TicketController {
	
	
	@Autowired
	private TicketPdfService  ticketPdfService;
	@Autowired
	private BookingRepository  bookingRepository;

	@GetMapping("/ticket/{pnr}")
	public ResponseEntity<byte[]> downloadTicket(@PathVariable String pnr)
	        throws Exception {

	    Booking booking = bookingRepository.findByPnrNumber(pnr)
	            .orElseThrow();

	    byte[] pdf = ticketPdfService.generateTicket(booking);

	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION,
	                    "attachment; filename=ticket.pdf")
	            .contentType(MediaType.APPLICATION_PDF)
	            .body(pdf);
	}
}
