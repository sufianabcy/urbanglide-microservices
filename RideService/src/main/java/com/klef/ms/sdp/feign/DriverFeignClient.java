package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.configuration.FeignClientInterceptorConfig;
import com.klef.ms.sdp.dto.DriverDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "DriverService", configuration = FeignClientInterceptorConfig.class)
public interface DriverFeignClient {

    @GetMapping("/drivers/display/{id}")
    DriverDTO getDriverById(@PathVariable("id") Long id);

    // expected (optional): DriverService answers 409 if the driver isn't in that status any more
    @PutMapping("/drivers/update/{id}")
    DriverDTO updateDriverStatus(@PathVariable("id") Long id,
                                 @RequestParam("status") String status,
                                 @RequestParam(value = "expected", required = false) String expected);
}
