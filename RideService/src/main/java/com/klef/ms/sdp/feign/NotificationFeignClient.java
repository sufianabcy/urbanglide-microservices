package com.klef.ms.sdp.feign;

import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.NotificationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "NotificationService")
public interface NotificationFeignClient {

    @PostMapping("/notifications/add")
    NotificationResponse sendNotification(@RequestBody NotificationRequest request);
}
