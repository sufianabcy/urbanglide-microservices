package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Resolved through Eureka, so calls are load-balanced across RideService instances
@FeignClient(name = "RideService")
public interface RideFeignClient {

    @PostMapping("/rides/add")
    RideResponse bookRide(@RequestBody RideRequest request);

    @GetMapping("/rides/display/{id}")
    RideResponse getRide(@PathVariable("id") Long id);

    @GetMapping("/rides/display/user/{userId}")
    List<RideResponse> getUserRides(@PathVariable("userId") Long userId);

    @GetMapping("/rides/display/driver/{driverId}")
    List<RideResponse> getDriverRides(@PathVariable("driverId") Long driverId);

    @GetMapping("/rides/display/available")
    List<RideResponse> getOpenRides();

    @GetMapping("/rides/displayall")
    List<RideResponse> getAllRides();

    @PutMapping("/rides/{id}/accept")
    RideResponse acceptRide(@PathVariable("id") Long id, @RequestParam("driverId") Long driverId);

    @PutMapping("/rides/{id}/start")
    RideResponse startRide(@PathVariable("id") Long id, @RequestParam("driverId") Long driverId);

    @PutMapping("/rides/{id}/complete")
    RideResponse completeRide(@PathVariable("id") Long id, @RequestParam("driverId") Long driverId);

    @PutMapping("/rides/{id}/cancel")
    RideResponse cancelRide(@PathVariable("id") Long id, @RequestParam("userId") Long userId);

    @PutMapping("/rides/{id}/pay")
    RideResponse payRide(@PathVariable("id") Long id, @RequestParam("userId") Long userId);
}
