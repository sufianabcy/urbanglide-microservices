package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import java.util.List;
import java.util.Map;

public interface RideService {
    RideResponse requestRide(RideRequest request);
    RideResponse getRideById(Long id);
    RideResponse acceptRide(Long id, Long driverId);
    RideResponse startRide(Long id, Long driverId);
    RideResponse completeRide(Long id, Long driverId);
    RideResponse cancelRide(Long id, Long userId);
    RideResponse payRide(Long id, Long userId);
    List<RideResponse> getUserRides(Long userId);
    List<RideResponse> getDriverRides(Long driverId);
    List<RideResponse> getAllRides();
    List<RideResponse> getAvailableRides();
    Map<String, Object> getRideWithDriverDetails(Long rideId);
}
