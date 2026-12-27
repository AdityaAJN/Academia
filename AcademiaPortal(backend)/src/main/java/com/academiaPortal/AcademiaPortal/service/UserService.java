package com.academiaPortal.AcademiaPortal.service;

import com.academiaPortal.AcademiaPortal.dto.LoginRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;
import com.academiaPortal.AcademiaPortal.dto.UserSession;
import com.academiaPortal.AcademiaPortal.dto.VerifyEmailRequest;

public interface UserService {
    RegisterResponse registerUser(RegisterRequest request);
    String verifyEmail(VerifyEmailRequest request);
    String resendOtp(LoginRequest request);
    UserSession login(LoginRequest request);
    UserSession currentUser(String email);
}
