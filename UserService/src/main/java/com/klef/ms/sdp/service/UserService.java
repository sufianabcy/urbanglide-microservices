package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;

public interface UserService {
    UserResponse getUserById(Long id);
    UserResponse registerUser(UserRequest request);
    UserResponse loginUser(LoginRequest request);
    UserResponse getUserByEmail(String email);
}
