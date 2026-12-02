package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import java.util.List;

public interface DriverService {
    DriverResponse addDriver(DriverRequest request);
    DriverResponse getDriverById(Long id);
    DriverResponse getDriverByUserId(Long userId);
    DriverResponse updateStatus(Long id, String status, String expected);
    List<DriverResponse> getAllDrivers();
}
