package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drivers")
public class DriverController {
    
    @Autowired
    private DriverService service;

    @GetMapping
    public String home() {
        return "Driver Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    // Called by UserService for a logged-in DRIVER account; userId and email come from that account
    @PostMapping("/add")
    public ResponseEntity<DriverResponse> registerDriver(@Valid @RequestBody DriverRequest request) {
        return new ResponseEntity<>(service.addDriver(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<DriverResponse>> getAllDrivers() {
        return ResponseEntity.ok(service.getAllDrivers());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<DriverResponse> getDriverById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDriverById(id));
    }

    // Called by UserService to find the driver profile of a logged-in DRIVER account
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<DriverResponse> getDriverByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getDriverByUserId(userId));
    }

    // Called by RideService. With expected=AVAILABLE the change only happens if the driver is still
    // AVAILABLE (otherwise 409), so a driver can't be given two rides at once.
    @PutMapping("/update/{id}")
    public ResponseEntity<DriverResponse> updateStatus(@PathVariable Long id, @RequestParam String status,
                                                       @RequestParam(required = false) String expected) {
        return ResponseEntity.ok(service.updateStatus(id, status, expected));
    }
}
