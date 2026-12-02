package com.klef.ms.sdp.service;

import com.klef.ms.sdp.entity.Role;

import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.exception.UnauthorizedException;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.klef.ms.sdp.exception.ConflictException;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private UserResponse mapToResponse(User u, String token) {
        if (u == null)
            return null;
        return UserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .role(u.getRole())
                .token(token)
                .build();
    }

    @Override
    public UserResponse getUserById(Long id) {
        User u = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToResponse(u, null);
    }

    @Override
    public UserResponse registerUser(UserRequest request) {
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email already exists");
        }
        User u = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf("ROLE_" + request.getRole()).name())
                .build();
        repository.save(u);
        String token = jwtUtil.generateToken(u);
        return mapToResponse(u, token);
    }

    @Override
    public UserResponse loginUser(LoginRequest request) {
        User u = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), u.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(u);
        return mapToResponse(u, token);
    }
    @Override
public UserResponse getUserByEmail(String email) {
    User u = repository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return mapToResponse(u, null);
}
}
