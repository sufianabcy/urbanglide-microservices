package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.DriverProfileRequest;
import com.klef.ms.sdp.dto.DriverResponse;

import java.util.List;

public interface DriverProfileService {
    DriverResponse createProfile(DriverProfileRequest request, Long userId, String email);
    List<DriverResponse> getAllDrivers();
    DriverResponse getMyProfile(Long userId);
    DriverResponse setAvailability(Long userId, String status);
}
