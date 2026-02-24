package com.skTravels.servicesImpl;

import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.skTravels.Dto.PaymentVerificationRequest;
import com.skTravels.entity.Booking;
import com.skTravels.entity.BookingSeat;
import com.skTravels.entity.TripSeat;
import com.skTravels.enums.BookingStatus;
import com.skTravels.enums.SeatStatus;
import com.skTravels.repository.BookingRepository;
import com.skTravels.repository.TripSeatRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentVerificationService {

    @Value("${razorpay.secret.key}")
    private String secret;
  
    @Autowired
    private  EmailService emailService;
    
    private final BookingRepository bookingRepository;
    private final TripSeatRepository tripSeatRepository;

    public void verifyPayment(PaymentVerificationRequest request) {

        Booking booking = bookingRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        String payload =
                request.getRazorpayOrderId() + "|" +
                request.getRazorpayPaymentId();

        String generatedSignature =
                HmacUtils.hmacSha256Hex(secret, payload);

        if (!generatedSignature.equals(request.getRazorpaySignature())) {
            throw new RuntimeException("Payment verification failed");
        }

        // ✅ PAYMENT SUCCESS
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus("SUCCESS");
        booking.setRazorpayPaymentId(request.getRazorpayPaymentId());
        booking.setRazorpaySignature(request.getRazorpaySignature());

        // ✅ NOW CONFIRM SEATS
        for (BookingSeat bs : booking.getBookingSeats()) {
            TripSeat seat = bs.getTripSeat();
            seat.setStatus(SeatStatus.BOOKED);
            seat.setLockExpiryTime(null);
        }
        
        try {
			emailService.sendTicket(booking);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
        bookingRepository.save(booking);
    }
}