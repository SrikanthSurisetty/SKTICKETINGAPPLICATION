package com.skTravels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.UserRegisterRequest;
import com.skTravels.Dto.UserResponse;
import com.skTravels.entity.Users;
import com.skTravels.security.CustomUserDetails;
import com.skTravels.service.UsersService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsersController {

    private final UsersService usersService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody UserRegisterRequest request) {
        Users user = usersService.registerUser(request);
        return ResponseEntity.ok(mapToResponse(user));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        // userDetails.getId() comes from the JWT we set up earlier!
        Users user = usersService.getAllUsers().stream()
                .filter(u -> u.getId().equals(userDetails.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return ResponseEntity.ok(mapToResponse(user));
    }

    private UserResponse mapToResponse(Users user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}


