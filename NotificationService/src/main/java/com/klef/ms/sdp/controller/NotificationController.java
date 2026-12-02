package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.NotificationResponse;
import com.klef.ms.sdp.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService service;

    @GetMapping
    public String home() {
        return "Notification Service Project";
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @PostMapping("/add")
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        return new ResponseEntity<>(service.sendNotification(request), HttpStatus.CREATED);
    }

    @GetMapping("/display/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getUserNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getNotificationsForUser(userId));
    }
}
