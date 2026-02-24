package com.skTravels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.Dto.UserRegisterRequest;
import com.skTravels.Dto.UserResponse;
import com.skTravels.entity.Users;
import com.skTravels.service.UsersService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsersService userService;

    @PostMapping("/create-admin")
    public ResponseEntity<UserResponse> createAdmin(@RequestBody UserRegisterRequest request) {
        Users admin = userService.createAdmin(request);
        return ResponseEntity.ok(mapToResponse(admin));
    }

    // Helper method to hide password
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