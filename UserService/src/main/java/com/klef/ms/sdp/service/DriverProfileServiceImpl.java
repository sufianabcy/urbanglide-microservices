package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.DriverProfileRequest;
import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.feign.DriverFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverProfileServiceImpl implements DriverProfileService {

    @Autowired
    private DriverFeignClient driverClient;

    @Override
    public DriverResponse createProfile(DriverProfileRequest request, Long userId, String email) {
        DriverRequest driverRequest = DriverRequest.builder()
                .userId(userId)
                .email(email)
                .name(request.getName())
                .phone(request.getPhone())
                .licenseNumber(request.getLicenseNumber())
                .vehicleDetails(request.getVehicleDetails())
                .build();
        return driverClient.addDriver(driverRequest);
    }

    @Override
    public List<DriverResponse> getAllDrivers() {
        return driverClient.getAllDrivers();
    }

    @Override
    public DriverResponse getMyProfile(Long userId) {
        return driverClient.getDriverByUserId(userId);
    }

    // A driver can go OFFLINE only from AVAILABLE, and back AVAILABLE only from OFFLINE. While BUSY on a
    // ride, DriverService answers 409, so a driver can't vanish in the middle of a ride.
    @Override
    public DriverResponse setAvailability(Long userId, String status) {
        String next = status.trim().toUpperCase();
        String expected = switch (next) {
            case "AVAILABLE" -> "OFFLINE";
            case "OFFLINE" -> "AVAILABLE";
            default -> throw new IllegalArgumentException("Status must be AVAILABLE or OFFLINE");
        };
        DriverResponse me = driverClient.getDriverByUserId(userId);
        return driverClient.updateStatus(me.getId(), next, expected);
    }
}
