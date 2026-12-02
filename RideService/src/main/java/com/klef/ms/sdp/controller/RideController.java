package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rides")
public class RideController {
    
    @Autowired
    private RideService service;

    @GetMapping
    public String home() {
        return "Ride Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @PostMapping("/add")
    public ResponseEntity<RideResponse> requestRide(@Valid @RequestBody RideRequest request) {
        return new ResponseEntity<>(service.requestRide(request), HttpStatus.CREATED);
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRideById(id));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<RideResponse> acceptRide(@PathVariable Long id, @RequestParam Long driverId) {
        return ResponseEntity.ok(service.acceptRide(id, driverId));
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<RideResponse> startRide(@PathVariable Long id, @RequestParam Long driverId) {
        return ResponseEntity.ok(service.startRide(id, driverId));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable Long id, @RequestParam Long driverId) {
        return ResponseEntity.ok(service.completeRide(id, driverId));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(service.cancelRide(id, userId));
    }

    // Retry the charge for a COMPLETED ride whose payment didn't go through (PaymentService was down)
    @PutMapping("/{id}/pay")
    public ResponseEntity<RideResponse> payRide(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(service.payRide(id, userId));
    }

    @GetMapping("/display/user/{userId}")
    public ResponseEntity<List<RideResponse>> getUserRides(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getUserRides(userId));
    }

    @GetMapping("/display/driver/{driverId}")
    public ResponseEntity<List<RideResponse>> getDriverRides(@PathVariable Long driverId) {
        return ResponseEntity.ok(service.getDriverRides(driverId));
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<RideResponse>> getAllRides() {
        return ResponseEntity.ok(service.getAllRides());
    }

    @GetMapping("/display/available")
    public ResponseEntity<List<RideResponse>> getAvailableRides() {
        return ResponseEntity.ok(service.getAvailableRides());
    }

    @GetMapping("/display/with-driver/{id}")
    public ResponseEntity<Map<String, Object>> getRideWithDriver(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRideWithDriverDetails(id));
    }
}
