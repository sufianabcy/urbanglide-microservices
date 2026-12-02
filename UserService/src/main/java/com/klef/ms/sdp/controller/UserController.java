package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService service;

    @GetMapping
    public String home() {
        return "User Service Project";
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(service.getUserByEmail(authentication.getName()));
    }

    @GetMapping("/test")
    public String test() {
        return "Test API Call";
    }

    @PostMapping("/add")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRequest request) {
        return new ResponseEntity<>(service.registerUser(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> loginUser(@RequestBody com.klef.ms.sdp.dto.LoginRequest request) {
        return ResponseEntity.ok(service.loginUser(request));
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserById(id));
    }
}
