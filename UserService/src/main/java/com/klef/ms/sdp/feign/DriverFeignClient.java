package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Resolved through Eureka, so calls are load-balanced across DriverService instances
@FeignClient(name = "DriverService")
public interface DriverFeignClient {

    @PostMapping("/drivers/add")
    DriverResponse addDriver(@RequestBody DriverRequest request);

    @GetMapping("/drivers/displayall")
    List<DriverResponse> getAllDrivers();

    @GetMapping("/drivers/by-user/{userId}")
    DriverResponse getDriverByUserId(@PathVariable("userId") Long userId);

    @PutMapping("/drivers/update/{id}")
    DriverResponse updateStatus(@PathVariable("id") Long id,
                                @RequestParam("status") String status,
                                @RequestParam(value = "expected", required = false) String expected);
}
