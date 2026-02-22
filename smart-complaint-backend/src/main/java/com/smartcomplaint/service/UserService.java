package com.smartcomplaint.service;

import com.smartcomplaint.dto.request.CreateUserRequest;
import com.smartcomplaint.dto.responce.UserResponse;
import com.smartcomplaint.entity.User;
import com.smartcomplaint.entity.enums.Role;
import com.smartcomplaint.exception.ResourceNotFoundException;
import com.smartcomplaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserResponse getProfile(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return userRepo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /** Admin: create a user with any role (ADMIN, OFFICER, CITIZEN) */
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepo.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();
        userRepo.save(user);
        return mapToResponse(user);
    }

    /** Admin: change a user's role */
    public void changeUserRole(Long id, String role) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(Role.valueOf(role.toUpperCase()));
        userRepo.save(user);
    }

    /** Admin: delete a user */
    public void deleteUser(Long id) {
        if (!userRepo.existsById(id)) {
            throw new ResourceNotFoundException("User not found");
        }
        userRepo.deleteById(id);
    }

    /** Get all users with a specific role (used for officer assignment dropdowns) */
    public List<UserResponse> getUsersByRole(String role) {
        return userRepo.findAll()
                .stream()
                .filter(u -> u.getRole().name().equalsIgnoreCase(role))
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
