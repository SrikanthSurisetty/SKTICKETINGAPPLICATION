package com.skTravels.servicesImpl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.skTravels.Dto.AuthResponse;
import com.skTravels.Dto.LoginRequest;
import com.skTravels.security.CustomUserDetails;
import com.skTravels.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest request) {
        // 1. Authenticate user
        // This will throw a BadCredentialsException if login fails
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2. Load UserDetails
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService
                .loadUserByUsername(request.getUsername());

        // 3. Generate Token with Custom Claims (userId is now inside!)
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token, "Login Successful");
    }
}
