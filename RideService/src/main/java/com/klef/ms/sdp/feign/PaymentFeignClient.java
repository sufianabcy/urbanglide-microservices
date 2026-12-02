package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.configuration.FeignClientInterceptorConfig;
import com.klef.ms.sdp.dto.PaymentDTO;
import com.klef.ms.sdp.dto.PaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PaymentService", configuration = FeignClientInterceptorConfig.class)
public interface PaymentFeignClient {

    @PostMapping("/payments/charge")
    PaymentDTO charge(@RequestBody PaymentRequest request);
}
