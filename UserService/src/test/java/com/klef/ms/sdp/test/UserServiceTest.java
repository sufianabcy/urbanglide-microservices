package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.UnauthorizedException;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;
import com.klef.ms.sdp.service.UserServiceImpl;

// Registration and login, with the database, password hashing and token creation replaced by mocks
@ExtendWith(MockitoExtension.class)
public class UserServiceTest
{
    @Mock private UserRepository repository;
    @Mock private JwtUtil jwtUtil;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl service;

    private UserRequest register(String email, String role)
    {
        UserRequest request = new UserRequest();
        request.setEmail(email);
        request.setPassword("Secret@123");
        request.setRole(role);
        return request;
    }

    private LoginRequest login(String email, String password)
    {
        return LoginRequest.builder().email(email).password(password).build();
    }

    @Test
    void testRegisterStoresRoleWithPrefixAndHashedPassword()
    {
        when(repository.findByEmail("rider@urbanglide.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed");
        when(repository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(jwtUtil.generateToken(any(User.class))).thenReturn("token");

        UserResponse response = service.registerUser(register("rider@urbanglide.com", "RIDER"));

        assertEquals("ROLE_RIDER", response.getRole()); // so hasRole('RIDER') works
        assertEquals("token", response.getToken());
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(u -> "hashed".equals(u.getPassword())));
    }

    @Test
    void testEmailCanOnlyBeRegisteredOnce()
    {
        when(repository.findByEmail("rider@urbanglide.com")).thenReturn(Optional.of(new User()));

        assertThrows(ConflictException.class, () -> service.registerUser(register("rider@urbanglide.com", "RIDER")));
        verify(repository, never()).save(any());
    }

    @Test
    void testWrongPasswordIsUnauthorized()
    {
        User user = User.builder().id(6L).email("rider@urbanglide.com").password("hashed").role("ROLE_RIDER").build();
        when(repository.findByEmail("rider@urbanglide.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> service.loginUser(login("rider@urbanglide.com", "wrong")));
        assertEquals("Invalid email or password", e.getMessage());
    }

    @Test
    void testUnknownEmailGetsTheSameAnswerAsAWrongPassword()
    {
        when(repository.findByEmail("nobody@urbanglide.com")).thenReturn(Optional.empty());

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> service.loginUser(login("nobody@urbanglide.com", "x")));
        assertEquals("Invalid email or password", e.getMessage()); // doesn't reveal whether the email exists
    }
}
