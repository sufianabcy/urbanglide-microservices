package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.PaymentDTO;
import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.exception.ServiceUnavailableException;
import com.klef.ms.sdp.feign.PaymentFeignClient;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// Ride -> Payment call, behind the "paymentService" circuit breaker. Business answers from PaymentService
// (409 already paid, 400 bad request) have no matching fallback, so they reach RideServiceImpl unchanged.
@Component
public class PaymentClient {

    @Autowired
    private PaymentFeignClient paymentClient;

    @CircuitBreaker(name = "paymentService", fallbackMethod = "paymentServiceDown")
    public PaymentDTO charge(PaymentRequest request) {
        return paymentClient.charge(request);
    }

    // PaymentService can't be reached (connection refused, no instance in Eureka, or the circuit is open)
    public PaymentDTO paymentServiceDown(PaymentRequest request, RetryableException e) {
        throw new ServiceUnavailableException("PaymentService is unavailable, please try again later");
    }

    public PaymentDTO paymentServiceDown(PaymentRequest request, FeignException.ServiceUnavailable e) {
        throw new ServiceUnavailableException("PaymentService is unavailable, please try again later");
    }

    public PaymentDTO paymentServiceDown(PaymentRequest request, CallNotPermittedException e) {
        throw new ServiceUnavailableException("PaymentService is unavailable, please try again later");
    }
}
