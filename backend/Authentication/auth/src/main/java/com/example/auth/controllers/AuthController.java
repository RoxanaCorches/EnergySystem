package com.example.auth.controllers;

import com.example.auth.dtos.AuthenticationRequest;
import com.example.auth.dtos.AuthenticationResponse;
import com.example.auth.dtos.RegisterRequest;
import com.example.auth.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody RegisterRequest request, @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String adminToken = (authorizationHeader != null) ? authorizationHeader.replace("Bearer ", "") : null;
        return ResponseEntity.ok(authService.register(request, adminToken));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}