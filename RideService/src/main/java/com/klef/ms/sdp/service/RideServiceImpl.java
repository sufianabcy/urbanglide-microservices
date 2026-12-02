package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.DriverDTO;
import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.PaymentDTO;
import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ForbiddenException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.exception.ServiceUnavailableException;
import com.klef.ms.sdp.feign.DriverFeignClient;
import feign.FeignException;
import com.klef.ms.sdp.feign.NotificationFeignClient;
import com.klef.ms.sdp.repository.RideRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RideServiceImpl implements RideService {

    private static final Logger log = LoggerFactory.getLogger(RideServiceImpl.class);

    // Used only for the estimate at booking; the final fare uses the real ride time
    private static final double AVERAGE_CITY_SPEED_KMH = 25.0;
    private static final double EARTH_RADIUS_KM = 6371.0;

    @Autowired
    private RideRepository repository;

    @Autowired
    private FareService fareService;

    @Autowired
    private DriverFeignClient driverClient;

    @Autowired
    private DriverStatusClient driverStatusClient;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired(required = false)
    private NotificationFeignClient notificationClient;

    private RideResponse mapToResponse(Ride r) {
        if(r == null) return null;
        return RideResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .driverId(r.getDriverId())
                .pickupLocationId(r.getPickupLocationId())
                .dropoffLocationId(r.getDropoffLocationId())
                .pickupLatitude(r.getPickupLatitude())
                .pickupLongitude(r.getPickupLongitude())
                .dropoffLatitude(r.getDropoffLatitude())
                .dropoffLongitude(r.getDropoffLongitude())
                .distanceKm(r.getDistanceKm())
                .status(r.getStatus() != null ? r.getStatus().name() : null)
                .estimatedFare(r.getEstimatedFare())
                .fare(r.getFare())
                .paymentMethod(r.getPaymentMethod())
                .paymentId(r.getPaymentId())
                .requestTime(r.getRequestTime())
                .acceptedAt(r.getAcceptedAt())
                .startedAt(r.getStartedAt())
                .completedAt(r.getCompletedAt())
                .build();
    }

    private Ride findRide(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ride #" + id + " not found"));
    }

    private void moveTo(Ride ride, RideStatus next) {
        if (!ride.getStatus().canMoveTo(next)) {
            throw new ConflictException("Ride #" + ride.getId() + " is " + ride.getStatus() + " and can't be moved to " + next);
        }
        ride.setStatus(next);
    }

    private void checkAssignedDriver(Ride ride, Long driverId) {
        if (ride.getDriverId() == null || !ride.getDriverId().equals(driverId)) {
            throw new ForbiddenException("Ride #" + ride.getId() + " is not assigned to driver #" + driverId);
        }
    }

    // Straight-line (haversine) distance between two points
    private static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public RideResponse requestRide(RideRequest request) {
        double distance = round2(distanceKm(request.getPickupLatitude(), request.getPickupLongitude(),
                request.getDropoffLatitude(), request.getDropoffLongitude()));
        double estimatedMinutes = distance / AVERAGE_CITY_SPEED_KMH * 60;

        Ride ride = Ride.builder()
                .userId(request.getUserId())
                .pickupLocationId(request.getPickupLocationId())
                .dropoffLocationId(request.getDropoffLocationId())
                .pickupLatitude(request.getPickupLatitude())
                .pickupLongitude(request.getPickupLongitude())
                .dropoffLatitude(request.getDropoffLatitude())
                .dropoffLongitude(request.getDropoffLongitude())
                .distanceKm(distance)
                .estimatedFare(round2(fareService.calculateFare(distance, estimatedMinutes)))
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CASH")
                .status(RideStatus.REQUESTED)
                .build();
        return mapToResponse(repository.save(ride));
    }

    @Override
    public RideResponse getRideById(Long id) {
        return mapToResponse(findRide(id));
    }

    @Override
    @Transactional
    public RideResponse acceptRide(Long id, Long driverId) {
        Ride ride = findRide(id);
        if (ride.getStatus() != RideStatus.REQUESTED) {
            throw new ConflictException("Ride #" + id + " is " + ride.getStatus() + " and can't be accepted");
        }
        int updated = repository.acceptIfRequested(id, driverId, LocalDateTime.now(), RideStatus.REQUESTED, RideStatus.ACCEPTED);
        if (updated == 0) {
            throw new ConflictException("Ride #" + id + " was just accepted by another driver");
        }

        // Ride -> Driver: the driver must still be AVAILABLE. Any error here rolls back the accept above,
        // so the ride goes back to REQUESTED for another driver.
        try {
            driverStatusClient.markBusy(driverId);
        } catch (FeignException.Conflict e) {
            throw new ConflictException("Driver #" + driverId + " is not available");
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Driver #" + driverId + " not found");
        }
        Ride accepted = findRide(id);
        sendRideNotification(accepted);
        return mapToResponse(accepted);
    }

    @Override
    public RideResponse startRide(Long id, Long driverId) {
        Ride ride = findRide(id);
        checkAssignedDriver(ride, driverId);
        moveTo(ride, RideStatus.IN_PROGRESS);
        ride.setStartedAt(LocalDateTime.now());
        Ride saved = repository.save(ride);
        sendRideNotification(saved);
        return mapToResponse(saved);
    }

    @Override
    public RideResponse completeRide(Long id, Long driverId) {
        Ride ride = findRide(id);
        checkAssignedDriver(ride, driverId);
        moveTo(ride, RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());

        double minutes = ride.getStartedAt() == null ? 0
                : Duration.between(ride.getStartedAt(), ride.getCompletedAt()).toSeconds() / 60.0;
        double distance = ride.getDistanceKm() != null ? ride.getDistanceKm() : 0;
        ride.setFare(round2(fareService.calculateFare(distance, minutes)));

        Ride saved = repository.save(ride);
        sendRideNotification(saved);

        // Ride -> Payment: charge the final fare. If PaymentService is down the ride stays COMPLETED
        // and can be paid later with PUT /rides/{id}/pay.
        try {
            saved = charge(saved);
        } catch (ServiceUnavailableException e) {
            log.warn("Ride #{} completed but not paid yet: {}", id, e.getMessage());
        }

        // Ride -> Driver: the ride is over either way, so the driver is free for the next one
        driverStatusClient.markAvailable(driverId);
        return mapToResponse(saved);
    }

    @Override
    public RideResponse cancelRide(Long id, Long userId) {
        Ride ride = findRide(id);
        if (!ride.getUserId().equals(userId)) {
            throw new ForbiddenException("Ride #" + id + " was not booked by user #" + userId);
        }
        boolean hadDriver = ride.getStatus() == RideStatus.ACCEPTED && ride.getDriverId() != null;
        moveTo(ride, RideStatus.CANCELLED);
        Ride saved = repository.save(ride);
        if (hadDriver) {
            driverStatusClient.markAvailable(ride.getDriverId());
        }
        sendRideNotification(saved);
        return mapToResponse(saved);
    }

    @Override
    public RideResponse payRide(Long id, Long userId) {
        Ride ride = findRide(id);
        if (!ride.getUserId().equals(userId)) {
            throw new ForbiddenException("Ride #" + id + " was not booked by user #" + userId);
        }
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new ConflictException("Ride #" + id + " is " + ride.getStatus() + "; only a COMPLETED ride can be paid");
        }
        return mapToResponse(charge(ride));
    }

    // Charges the ride's final fare and moves it to PAID. Throws ServiceUnavailableException when
    // PaymentService can't be reached.
    private Ride charge(Ride ride) {
        PaymentRequest request = PaymentRequest.builder()
                .rideId(ride.getId())
                .userId(ride.getUserId())
                .amount(ride.getFare())
                .paymentMethod(ride.getPaymentMethod() != null ? ride.getPaymentMethod() : "CASH")
                .build();
        try {
            PaymentDTO payment = paymentClient.charge(request);
            ride.setPaymentId(payment.getId());
        } catch (FeignException.Conflict e) {
            log.info("Ride #{} was already paid", ride.getId()); // an earlier attempt went through
        }
        moveTo(ride, RideStatus.PAID);
        Ride saved = repository.save(ride);
        sendRideNotification(saved);
        return saved;
    }

    private void sendRideNotification(Ride ride) {
        if (notificationClient == null || ride.getUserId() == null) {
            return;
        }
        String message = switch (ride.getStatus()) {
            case ACCEPTED -> "Your ride #" + ride.getId() + " has been accepted by driver #" + ride.getDriverId() + ".";
            case IN_PROGRESS -> "Your ride #" + ride.getId() + " has started.";
            case COMPLETED -> "Your ride #" + ride.getId() + " has been completed. Fare: " + ride.getFare() + ". Thank you for riding with us!";
            case CANCELLED -> "Your ride #" + ride.getId() + " has been cancelled.";
            case PAID -> "Payment of " + ride.getFare() + " by " + ride.getPaymentMethod() + " received for ride #" + ride.getId() + ".";
            default -> null;
        };
        if (message == null) {
            return;
        }
        try {
            NotificationRequest req = NotificationRequest.builder()
                    .recipientId(ride.getUserId())
                    .message(message)
                    .type("PUSH")
                    .build();
            notificationClient.sendNotification(req);
        } catch (Exception e) {
            System.err.println("Failed to send notification for ride #" + ride.getId() + ": " + e.getMessage());
        }
    }

    @Override
    public List<RideResponse> getUserRides(Long userId) {
        return repository.findByUserId(userId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getDriverRides(Long driverId) {
        return repository.findByDriverId(driverId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getAllRides() {
        return repository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<RideResponse> getAvailableRides() {
        return repository.findByStatus(RideStatus.REQUESTED).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @CircuitBreaker(name = "driverService", fallbackMethod = "driverFallback")
    public Map<String, Object> getRideWithDriverDetails(Long rideId) {
        RideResponse ride = getRideById(rideId);
        Map<String, Object> response = new HashMap<>();
        response.put("ride", ride);

        if (ride != null && ride.getDriverId() != null) {
            DriverDTO driver = driverClient.getDriverById(ride.getDriverId());
            response.put("driver", driver);
        } else {
            response.put("driver", "No driver assigned yet.");
        }

        return response;
    }

    public Map<String, Object> driverFallback(Long rideId, Throwable t) {
        RideResponse ride = getRideById(rideId);
        Map<String, Object> response = new HashMap<>();
        response.put("ride", ride);
        response.put("driver", "Circuit Breaker Active: Driver Service is temporarily down.");
        response.put("error", t.getMessage());
        return response;
    }
}
