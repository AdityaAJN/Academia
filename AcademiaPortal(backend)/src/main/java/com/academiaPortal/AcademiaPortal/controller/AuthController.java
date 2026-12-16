
package com.academiaPortal.AcademiaPortal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;
import com.academiaPortal.AcademiaPortal.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // User Registration API
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = userService.registerUser(request);

        return ResponseEntity.ok(response);
    }

    // Email OTP Verification API
    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(
            @RequestParam String email,
            @RequestParam String otp) {

        String response = userService.verifyEmail(email, otp);

        return ResponseEntity.ok(response);
    }
}
