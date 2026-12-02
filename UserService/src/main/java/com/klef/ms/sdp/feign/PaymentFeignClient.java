package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "PaymentService")
public interface PaymentFeignClient {

    @GetMapping("/payments/display/user/{userId}")
    List<PaymentResponse> getUserPayments(@PathVariable("userId") Long userId);
}
