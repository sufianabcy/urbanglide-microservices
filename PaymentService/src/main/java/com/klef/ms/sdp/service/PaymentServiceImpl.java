package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private PaymentRepository repository;

    private PaymentResponse mapToResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .rideId(p.getRideId())
                .userId(p.getUserId())
                .amount(p.getAmount())
                .paymentMethod(p.getPaymentMethod())
                .status(p.getStatus())
                .transactionId(p.getTransactionId())
                .timestamp(p.getTimestamp())
                .build();
    }

    // Called by RideService when a ride is completed (Ride -> Payment). The payment gateway is simulated:
    // every valid charge succeeds and gets a transaction reference.
    @Override
    public synchronized PaymentResponse chargeRide(PaymentRequest request) {
        if (repository.existsByRideIdAndStatus(request.getRideId(), "COMPLETED")) {
            throw new ConflictException("Ride #" + request.getRideId() + " is already paid");
        }
        Payment payment = Payment.builder()
                .rideId(request.getRideId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status("COMPLETED")
                .transactionId("TXN-" + UUID.randomUUID())
                .build();
        Payment saved = repository.save(payment);
        log.info("Charged {} for ride #{} by {} ({})", saved.getAmount(), saved.getRideId(),
                saved.getPaymentMethod(), saved.getTransactionId());
        return mapToResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        return mapToResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment #" + id + " not found")));
    }

    @Override
    public List<PaymentResponse> getPaymentsForRide(Long rideId) {
        return repository.findByRideId(rideId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsForUser(Long userId) {
        return repository.findByUserId(userId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }
}
