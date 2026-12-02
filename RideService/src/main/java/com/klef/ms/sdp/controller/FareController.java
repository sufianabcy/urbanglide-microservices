package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.FareRequest;
import com.klef.ms.sdp.dto.FareResponse;
import com.klef.ms.sdp.service.FareService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pricing")
public class FareController {
    
    @Autowired
    private FareService service;

    @GetMapping
    public String home() {
        return "Pricing Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @GetMapping("/display/rates")
    public ResponseEntity<FareResponse> getRates() {
        return ResponseEntity.ok(service.getRates());
    }

    @PutMapping("/update/rates")
    public ResponseEntity<FareResponse> updateRates(@Valid @RequestBody FareRequest request) {
        return ResponseEntity.ok(service.updateRates(request));
    }

    @GetMapping("/calculate")
    public ResponseEntity<Double> calculateFare(@RequestParam Double distanceKm, @RequestParam Double durationMinutes) {
        return ResponseEntity.ok(service.calculateFare(distanceKm, durationMinutes));
    }
}
