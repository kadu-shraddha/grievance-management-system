package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.LoginRequest;
import com.shraddha.grievance.dto.LoginResponse;
import com.shraddha.grievance.dto.RegisterRequest;
import com.shraddha.grievance.dto.UserResponse;
import com.shraddha.grievance.entity.User;
import com.shraddha.grievance.enums.Role;
import com.shraddha.grievance.exception.DuplicateResourceException;
import com.shraddha.grievance.exception.InvalidCredentialsException;
import com.shraddha.grievance.repository.UserRepository;
import com.shraddha.grievance.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtUtil jwtUtil;

    @InjectMocks
    AuthService authService;

    @Test
    void register_savesHashedPasswordAndReturnsCitizen() {
        RegisterRequest request =
                new RegisterRequest("Test", "test@test.com", "secret123", "9999999999");

        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse response = authService.register(request);

        assertEquals(1L, response.id());
        assertEquals("test@test.com", response.email());
        assertEquals(Role.CITIZEN, response.role());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("hashed", captor.getValue().getPassword());
    }

    @Test
    void register_duplicateEmail_throwsAndDoesNotSave() {
        RegisterRequest request =
                new RegisterRequest("Test", "test@test.com", "secret123", "9999999999");

        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_validCredentials_returnsToken() {
        User user = new User();
        user.setEmail("test@test.com");
        user.setPassword("hashed");
        user.setRole(Role.CITIZEN);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("test@test.com", Role.CITIZEN)).thenReturn("token123");

        LoginResponse response =
                authService.login(new LoginRequest("test@test.com", "secret123"));

        assertEquals("token123", response.token());
        assertEquals("test@test.com", response.email());
        assertEquals(Role.CITIZEN, response.role());
    }

    @Test
    void login_wrongPassword_throwsAndGivesNoToken() {
        User user = new User();
        user.setEmail("test@test.com");
        user.setPassword("hashed");
        user.setRole(Role.CITIZEN);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("test@test.com", "wrong")));

        verify(jwtUtil, never()).generateToken(any(), any());
    }

    @Test
    void login_unknownEmail_throws() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("nobody@test.com", "secret123")));
    }
}