package com.skTravels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.PaymentVerificationRequest;
import com.skTravels.servicesImpl.PaymentService;
import com.skTravels.servicesImpl.PaymentVerificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentVerificationService verificationService;

    // ✅ Create Razorpay Order
    @PostMapping("/create-order/{pnr}")
    public ResponseEntity<?> createOrder(@PathVariable String pnr) throws Exception {
        return ResponseEntity.ok(paymentService.createOrder(pnr));
    }

    // ✅ Verify Payment
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(
            @RequestBody PaymentVerificationRequest request) throws Exception {

        verificationService.verifyPayment(request);

        return ResponseEntity.ok("✅ Payment verified & booking confirmed");
    }
}