package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.AuthResponse;
import com.studentstudyplanner.dto.RegisterRequest;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    public AuthResponse toResponse(User user) {
        return new AuthResponse(user.getId(), user.getName(), user.getEmail());
    }
}
