package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.repository.DriverRepository;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DriverServiceImpl implements DriverService {
    
    private static final Set<String> STATUSES = Set.of("AVAILABLE", "BUSY", "OFFLINE");

    @Autowired
    private DriverRepository repository;
    private DriverResponse mapToResponse(Driver driver) {
        if(driver == null) return null;
        return DriverResponse.builder()
                .id(driver.getId())
                .name(driver.getName())
                .email(driver.getEmail())
                .phone(driver.getPhone())
                .licenseNumber(driver.getLicenseNumber())
                .vehicleDetails(driver.getVehicleDetails())
                .status(driver.getStatus())
                .build();
    }

    // The account (email, password, role) lives in UserService; this only stores the driver's profile
    @Override
    public DriverResponse addDriver(DriverRequest request) {
        if (repository.findByUserId(request.getUserId()).isPresent()) {
            throw new ConflictException("Driver profile already exists");
        }
        Driver driver = Driver.builder()
                .userId(request.getUserId())
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .licenseNumber(request.getLicenseNumber())
                .vehicleDetails(request.getVehicleDetails())
                .status("AVAILABLE")
                .build();
        return mapToResponse(repository.save(driver));
    }

    @Override
    public DriverResponse getDriverById(Long id) {
        return mapToResponse(findDriver(id));
    }

    @Override
    public DriverResponse getDriverByUserId(Long userId) {
        return mapToResponse(repository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException(
                "No driver profile for user #" + userId + "; create one with POST /users/drivers/profile")));
    }

    @Override
    @Transactional
    public DriverResponse updateStatus(Long id, String status, String expected) {
        String next = checkStatus(status);
        Driver driver = findDriver(id);
        if (expected == null) {
            driver.setStatus(next);
            return mapToResponse(repository.save(driver));
        }
        // Only change it if the driver is still in the expected status, in one statement
        int updated = repository.updateStatusIfCurrent(id, checkStatus(expected), next);
        if (updated == 0) {
            throw new ConflictException("Driver #" + id + " is " + driver.getStatus() + ", not " + expected);
        }
        return mapToResponse(findDriver(id));
    }

    @Override
    public List<DriverResponse> getAllDrivers() {
        return repository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Driver findDriver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Driver #" + id + " not found"));
    }

    private String checkStatus(String status) {
        String value = status.trim().toUpperCase();
        if (!STATUSES.contains(value)) {
            throw new IllegalArgumentException("Unknown driver status: " + status + " (use AVAILABLE, BUSY or OFFLINE)");
        }
        return value;
    }
}
