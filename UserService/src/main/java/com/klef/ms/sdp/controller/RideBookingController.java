package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.RideBookingRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.service.RideFlowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Client-facing ride and payment endpoints. The caller's id comes from the token, never from the request,
// so riders and drivers can only act on their own rides.
@RestController
@RequestMapping("/users")
public class RideBookingController {

    @Autowired
    private RideFlowService service;

    private Long uid(Authentication authentication) {
        return (Long) authentication.getDetails();
    }

    // ---- Rider ----

    @PostMapping("/rides/book")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RideResponse> bookRide(@Valid @RequestBody RideBookingRequest request, Authentication authentication) {
        return new ResponseEntity<>(service.bookRide(request, uid(authentication)), HttpStatus.CREATED);
    }

    @GetMapping("/rides/my")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<List<RideResponse>> getMyRides(Authentication authentication) {
        return ResponseEntity.ok(service.getMyRides(uid(authentication)));
    }

    @PutMapping("/rides/{id}/cancel")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(service.cancelRide(id, uid(authentication)));
    }

    // Retry the payment of a COMPLETED ride if it didn't go through when the ride ended
    @PutMapping("/rides/{id}/pay")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RideResponse> payRide(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(service.payRide(id, uid(authentication)));
    }

    @GetMapping("/payments/my")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(Authentication authentication) {
        return ResponseEntity.ok(service.getMyPayments(uid(authentication)));
    }

    // ---- Driver ----

    @GetMapping("/rides/open")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<RideResponse>> getOpenRides() {
        return ResponseEntity.ok(service.getOpenRides());
    }

    @PutMapping("/rides/{id}/accept")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponse> acceptRide(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(service.acceptRide(id, uid(authentication)));
    }

    @PutMapping("/rides/{id}/start")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponse> startRide(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(service.startRide(id, uid(authentication)));
    }

    // Completing charges the fare (Ride -> Payment) and frees the driver (Ride -> Driver)
    @PutMapping("/rides/{id}/complete")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponse> completeRide(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(service.completeRide(id, uid(authentication)));
    }

    @GetMapping("/drivers/rides")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<RideResponse>> getDriverRides(Authentication authentication) {
        return ResponseEntity.ok(service.getDriverRides(uid(authentication)));
    }

    // ---- Any logged-in user (ownership is checked), and admins ----

    @GetMapping("/rides/{id}")
    public ResponseEntity<RideResponse> getRide(@PathVariable Long id, Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(service.getRide(id, uid(authentication), role));
    }

    @GetMapping("/rides")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RideResponse>> getAllRides() {
        return ResponseEntity.ok(service.getAllRides());
    }
}
