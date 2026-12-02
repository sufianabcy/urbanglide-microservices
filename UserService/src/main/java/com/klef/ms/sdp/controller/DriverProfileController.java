package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.DriverProfileRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.service.DriverProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Client-facing driver endpoints; DriverService itself is only reached through here
@RestController
@RequestMapping("/users/drivers")
public class DriverProfileController {

    @Autowired
    private DriverProfileService service;

    @PostMapping("/profile")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> createProfile(@Valid @RequestBody DriverProfileRequest request, Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return new ResponseEntity<>(service.createProfile(request, userId, authentication.getName()), HttpStatus.CREATED);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(service.getMyProfile((Long) authentication.getDetails()));
    }

    // Go online (AVAILABLE) or offline (OFFLINE)
    @PutMapping("/status")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> setAvailability(@RequestParam String status, Authentication authentication) {
        return ResponseEntity.ok(service.setAvailability((Long) authentication.getDetails(), status));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DriverResponse>> getAllDrivers() {
        return ResponseEntity.ok(service.getAllDrivers());
    }
}
