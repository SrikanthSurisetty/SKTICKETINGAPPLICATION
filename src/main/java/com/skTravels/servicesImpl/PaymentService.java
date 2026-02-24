package com.skTravels.servicesImpl;


import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.skTravels.Dto.PaymentVerificationRequest;
import com.skTravels.entity.Booking;
import com.skTravels.enums.BookingStatus;
import com.skTravels.repository.BookingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.secret.key}")
    private String keySecret;

    private final BookingRepository bookingRepository;
    
    @Autowired
    private EmailService emailService; // ✅ FIX 1

    // ================= CREATE RAZORPAY ORDER =================
    public Map<String, Object> createOrder(String pnr) throws Exception {

        Booking booking = bookingRepository
                .findByPnrNumber(pnr)   // ⚠ must match entity field
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject options = new JSONObject();
        options.put(
                "amount",
                booking.getTotalAmount()
                        .multiply(new BigDecimal(100))
                        .intValue()
        );
        options.put("currency", "INR");
        options.put("receipt", pnr);

        Order order = client.orders.create(options);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));
        response.put("key", keyId);
        response.put("pnr", pnr);

        return response;
    }

    // ================= VERIFY PAYMENT =================
    public void verifyPayment(PaymentVerificationRequest request) throws Exception {

        Booking booking = bookingRepository
                .findByPnrNumber(request.getPnr()) // ✅ SAME method
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Razorpay payload
        String payload =
                request.getRazorpayOrderId() + "|" +
                request.getRazorpayPaymentId();

        // ✅ FIX 2 — use keySecret (not razorpaySecret)
        String generatedSignature =
                org.apache.commons.codec.digest.HmacUtils
                        .hmacSha256Hex(keySecret, payload);

        if (!generatedSignature.equals(request.getRazorpaySignature())) {
            throw new RuntimeException("Payment verification failed");
        }

        // Update booking
        booking.setRazorpayOrderId(request.getRazorpayOrderId());
        booking.setRazorpayPaymentId(request.getRazorpayPaymentId());
        booking.setRazorpaySignature(request.getRazorpaySignature());

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentCompleted(true);

        bookingRepository.save(booking);

        // ✅ Send ticket email
        emailService.sendTicket(booking);
    }
}