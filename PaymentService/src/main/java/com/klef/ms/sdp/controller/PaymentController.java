package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    
    @Autowired
    private PaymentService service;

    @GetMapping
    public String home() {
        return "Payment Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    // Called by RideService when a ride is completed; the amount is the ride's final fare
    @PostMapping("/charge")
    public ResponseEntity<PaymentResponse> chargeRide(@Valid @RequestBody PaymentRequest request) {
        return new ResponseEntity<>(service.chargeRide(request), HttpStatus.CREATED);
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPaymentById(id));
    }

    @GetMapping("/display/ride/{rideId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsForRide(@PathVariable Long rideId) {
        return ResponseEntity.ok(service.getPaymentsForRide(rideId));
    }

    @GetMapping("/display/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getPaymentsForUser(userId));
    }
}
