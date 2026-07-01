package com.fitness.userservice.service;

import com.fitness.userservice.DTO.request.RegisterRequest;
import com.fitness.userservice.DTO.response.UserResponse;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private  final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserResponse register(RegisterRequest request) {
        log.info("Inside UserService : register() {}", request);
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
           User existingUser = userRepository.findByEmail(request.getEmail());
           UserResponse response = mapToUserResponse(existingUser);
           return response;
        }

        // Create new user
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setKeycloakId(request.getKeycloakId());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // In production, hash the password!

        // Save user to database
        User savedUser = userRepository.save(user);
        UserResponse response = mapToUserResponse(savedUser);
        return response;

    }

    public UserResponse getUserById(String id) {
        log.info("Inside UserService : getUserById() {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserResponse response = mapToUserResponse(user);
        return response;
    }
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId().toString());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setCreatedAt(user.getCreatedAt());
        response.setKeycloakId(user.getKeycloakId());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }

    public Boolean existById(String id) {
        log.info("Inside UserService : existById() {}", id);
        return userRepository.existsByKeycloakId(id);
    }
}
