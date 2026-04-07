package com.digitalpartner.bankingapp.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digitalpartner.bankingapp.auth.dto.AuthenticationRequest;
import com.digitalpartner.bankingapp.auth.dto.AuthenticationResponse;
import com.digitalpartner.bankingapp.auth.dto.UserCreationDto;
import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.services.AuthenticationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "AUTHENTICATION", description = "APIs for user login and registration")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    // -------------------------------
    // LOGIN
    // -------------------------------
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user and return JWT token")
    @ApiResponse(responseCode = "200", description = "Login successful")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
        AuthenticationResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }

    // -------------------------------
    // REGISTER USER
    // -------------------------------
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Register user with specified role")
    @ApiResponse(responseCode = "201", description = "User registered successfully")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody UserCreationDto userDto,
            @RequestParam BankUserRole role
    ) {
        AuthenticationResponse response = authenticationService.registerUser(userDto, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -------------------------------
    // GET CURRENTLY LOGGED-IN USER
    // -------------------------------
    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Retrieve currently authenticated user's details")
    @ApiResponse(responseCode = "200", description = "Current user retrieved successfully")
    public ResponseEntity<BankUser> currentUser() {
        BankUser user = authenticationService.getCurrentUser();
        return ResponseEntity.ok(user);
    }
}