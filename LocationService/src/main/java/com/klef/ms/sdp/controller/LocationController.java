package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.LocationRequest;
import com.klef.ms.sdp.dto.LocationResponse;
import com.klef.ms.sdp.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locations")
public class LocationController {
    
    @Autowired
    private LocationService service;

    @GetMapping
    public String home() {
        return "Location Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @PostMapping("/add")
    public ResponseEntity<LocationResponse> addLocation(@Valid @RequestBody LocationRequest request) {
        return new ResponseEntity<>(service.addLocation(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(service.getAllLocations());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getLocationById(id));
    }
}
