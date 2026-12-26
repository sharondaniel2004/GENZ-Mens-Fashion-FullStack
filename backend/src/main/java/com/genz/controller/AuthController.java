package com.genz.controller;

import com.genz.dto.request.LoginRequest;
import com.genz.dto.response.ApiResponse;
import com.genz.dto.response.AuthResponse;
import com.genz.entity.Admin;
import com.genz.repository.AdminRepository;
import com.genz.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Admin login returning a signed JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AdminRepository adminRepository;

    @PostMapping("/login")
    @Operation(summary = "Authenticate admin user and issue JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Admin admin = adminRepository.findByEmailIgnoreCase(userDetails.getUsername()).orElseThrow();
        String token = jwtService.generateToken(userDetails, admin.getRole());

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .email(admin.getEmail())
                .fullName(admin.getFullName())
                .role(admin.getRole())
                .build();

        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }
}
