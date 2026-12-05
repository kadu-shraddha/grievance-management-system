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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email()))
        {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(Role.CITIZEN);

        User saved = userRepository.save(user);

        return new UserResponse(saved.getId(),saved.getName(),saved.getEmail(),saved.getRole());
    }
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return new LoginResponse(token, user.getEmail(), user.getRole());
    }
    }

