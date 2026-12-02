package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.RideBookingRequest;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.feign.DriverFeignClient;
import com.klef.ms.sdp.feign.PaymentFeignClient;
import com.klef.ms.sdp.feign.RideFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RideFlowServiceImpl implements RideFlowService {

    @Autowired
    private RideFeignClient rideClient;

    @Autowired
    private DriverFeignClient driverClient;

    @Autowired
    private PaymentFeignClient paymentClient;

    // A DRIVER account's id in UserService is not its driver id; look up its profile in DriverService
    private Long driverIdOf(Long userId) {
        return driverClient.getDriverByUserId(userId).getId();
    }

    @Override
    public RideResponse bookRide(RideBookingRequest request, Long userId) {
        RideRequest rideRequest = RideRequest.builder()
                .userId(userId)
                .pickupLatitude(request.getPickupLatitude())
                .pickupLongitude(request.getPickupLongitude())
                .dropoffLatitude(request.getDropoffLatitude())
                .dropoffLongitude(request.getDropoffLongitude())
                .paymentMethod(request.getPaymentMethod())
                .build();
        return rideClient.bookRide(rideRequest);
    }

    @Override
    public List<RideResponse> getMyRides(Long userId) {
        return rideClient.getUserRides(userId);
    }

    @Override
    public RideResponse cancelRide(Long rideId, Long userId) {
        return rideClient.cancelRide(rideId, userId);
    }

    @Override
    public RideResponse payRide(Long rideId, Long userId) {
        return rideClient.payRide(rideId, userId);
    }

    @Override
    public List<PaymentResponse> getMyPayments(Long userId) {
        return paymentClient.getUserPayments(userId);
    }

    @Override
    public List<RideResponse> getOpenRides() {
        return rideClient.getOpenRides();
    }

    @Override
    public RideResponse acceptRide(Long rideId, Long userId) {
        return rideClient.acceptRide(rideId, driverIdOf(userId));
    }

    @Override
    public RideResponse startRide(Long rideId, Long userId) {
        return rideClient.startRide(rideId, driverIdOf(userId));
    }

    @Override
    public RideResponse completeRide(Long rideId, Long userId) {
        return rideClient.completeRide(rideId, driverIdOf(userId));
    }

    @Override
    public List<RideResponse> getDriverRides(Long userId) {
        return rideClient.getDriverRides(driverIdOf(userId));
    }

    // Admins see any ride; a rider only their own, a driver only the rides assigned to them
    @Override
    public RideResponse getRide(Long rideId, Long userId, String role) {
        RideResponse ride = rideClient.getRide(rideId);
        boolean allowed = switch (role) {
            case "ROLE_ADMIN" -> true;
            case "ROLE_RIDER" -> userId.equals(ride.getUserId());
            case "ROLE_DRIVER" -> driverIdOf(userId).equals(ride.getDriverId());
            default -> false;
        };
        if (!allowed) {
            throw new AccessDeniedException("Ride #" + rideId + " is not yours");
        }
        return ride;
    }

    @Override
    public List<RideResponse> getAllRides() {
        return rideClient.getAllRides();
    }
}
