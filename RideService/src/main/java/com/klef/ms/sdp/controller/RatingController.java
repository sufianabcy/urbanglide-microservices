package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.RatingRequest;
import com.klef.ms.sdp.dto.RatingResponse;
import com.klef.ms.sdp.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ratings")
public class RatingController {
    
    @Autowired
    private RatingService service;

    @GetMapping
    public String home() {
        return "Rating Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @PostMapping("/add")
    public ResponseEntity<RatingResponse> submitRating(@Valid @RequestBody RatingRequest request) {
        return new ResponseEntity<>(service.submitRating(request), HttpStatus.CREATED);
    }

    @GetMapping("/display/ride/{rideId}")
    public ResponseEntity<RatingResponse> getRideRating(@PathVariable Long rideId) {
        return ResponseEntity.ok(service.getRideRating(rideId));
    }

    @GetMapping("/display/driver/{driverId}")
    public ResponseEntity<List<RatingResponse>> getDriverRatings(@PathVariable Long driverId) {
        return ResponseEntity.ok(service.getDriverRatings(driverId));
    }

    @GetMapping("/display/driver/{driverId}/average")
    public ResponseEntity<Double> getDriverAverageRating(@PathVariable Long driverId) {
        return ResponseEntity.ok(service.getDriverAverageRating(driverId));
    }
}
