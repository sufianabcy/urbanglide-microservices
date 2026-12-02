package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.RideBookingRequest;
import com.klef.ms.sdp.dto.RideResponse;

import java.util.List;

// The ride flow as riders, drivers and admins see it; every call goes to RideService or PaymentService
public interface RideFlowService {
    RideResponse bookRide(RideBookingRequest request, Long userId);
    List<RideResponse> getMyRides(Long userId);
    RideResponse cancelRide(Long rideId, Long userId);
    RideResponse payRide(Long rideId, Long userId);
    List<PaymentResponse> getMyPayments(Long userId);

    List<RideResponse> getOpenRides();
    RideResponse acceptRide(Long rideId, Long userId);
    RideResponse startRide(Long rideId, Long userId);
    RideResponse completeRide(Long rideId, Long userId);
    List<RideResponse> getDriverRides(Long userId);

    RideResponse getRide(Long rideId, Long userId, String role);
    List<RideResponse> getAllRides();
}
