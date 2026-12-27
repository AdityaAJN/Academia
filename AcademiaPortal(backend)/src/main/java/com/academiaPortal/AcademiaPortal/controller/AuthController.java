package com.academiaPortal.AcademiaPortal.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import com.academiaPortal.AcademiaPortal.dto.LoginRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;
import com.academiaPortal.AcademiaPortal.dto.UserSession;
import com.academiaPortal.AcademiaPortal.dto.VerifyEmailRequest;
import com.academiaPortal.AcademiaPortal.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final SecurityContextRepository contextRepository;

    public AuthController(UserService userService, SecurityContextRepository contextRepository) {
        this.userService = userService;
        this.contextRepository = contextRepository;
    }

    // The React app gets a fresh CSRF token before making a POST request.
    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken csrf) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
            Map.of("token", csrf.getToken(), "headerName", csrf.getHeaderName()));
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.registerUser(request));
    }

    // Use JSON rather than query strings so codes and passwords stay out of URLs.
    @PostMapping("/verify-email")
    public Map<String, String> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return Map.of("message", userService.verifyEmail(request));
    }

    @PostMapping("/resend-otp")
    public Map<String, String> resendOtp(@Valid @RequestBody LoginRequest request) {
        return Map.of("message", userService.resendOtp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserSession> login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        UserSession user = userService.login(request);
        // Rotate the session ID to protect against session fixation.
        servletRequest.getSession(true);
        servletRequest.changeSessionId();
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
            user.email(), null, List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name())));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, servletRequest, servletResponse);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(user);
    }

    @GetMapping("/me")
    public ResponseEntity<UserSession> me(Authentication authentication) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(userService.currentUser(authentication.getName()));
    }
}
