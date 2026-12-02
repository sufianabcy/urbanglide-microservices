package com.klef.ms.sdp.service;

import com.klef.ms.sdp.exception.ServiceUnavailableException;
import com.klef.ms.sdp.feign.DriverFeignClient;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// Ride -> Driver calls, behind the "driverService" circuit breaker. A separate bean so the
// @CircuitBreaker proxies apply when RideServiceImpl calls these methods.
@Component
public class DriverStatusClient {

    private static final Logger log = LoggerFactory.getLogger(DriverStatusClient.class);

    @Autowired
    private DriverFeignClient driverClient;

    // Must succeed for a ride to be accepted. Business answers from DriverService (404 no such driver,
    // 409 driver not AVAILABLE) have no matching fallback, so they reach RideServiceImpl unchanged.
    @CircuitBreaker(name = "driverService", fallbackMethod = "driverServiceDown")
    public void markBusy(Long driverId) {
        driverClient.updateDriverStatus(driverId, "BUSY", "AVAILABLE");
    }

    // Best effort: a ride that finished or was cancelled stays that way even if the driver can't be freed
    @CircuitBreaker(name = "driverService", fallbackMethod = "markAvailableFailed")
    public void markAvailable(Long driverId) {
        driverClient.updateDriverStatus(driverId, "AVAILABLE", null);
    }

    // DriverService can't be reached (connection refused, no instance in Eureka, or the circuit is open)
    public void driverServiceDown(Long driverId, RetryableException e) {
        throw new ServiceUnavailableException("DriverService is unavailable, please try again later");
    }

    public void driverServiceDown(Long driverId, FeignException.ServiceUnavailable e) {
        throw new ServiceUnavailableException("DriverService is unavailable, please try again later");
    }

    public void driverServiceDown(Long driverId, CallNotPermittedException e) {
        throw new ServiceUnavailableException("DriverService is unavailable, please try again later");
    }

    public void markAvailableFailed(Long driverId, Throwable t) {
        log.warn("Could not set driver #{} back to AVAILABLE: {}", driverId, t.getMessage());
    }
}
