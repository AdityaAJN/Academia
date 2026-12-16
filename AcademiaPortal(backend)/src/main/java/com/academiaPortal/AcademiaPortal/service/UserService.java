
package com.academiaPortal.AcademiaPortal.service;

import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;

public interface UserService {

    RegisterResponse registerUser(RegisterRequest request);
    String verifyEmail(String email, String otp);

}
