
package com.academiaPortal.AcademiaPortal.ServiceImpl;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;
import com.academiaPortal.AcademiaPortal.entity.User;
import com.academiaPortal.AcademiaPortal.enums.Role;
import com.academiaPortal.AcademiaPortal.enums.UserStatus;
import com.academiaPortal.AcademiaPortal.repository.UserRepository;
import com.academiaPortal.AcademiaPortal.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check whether email already exists
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already registered!");
        }

        // Prevent public TPO registration
        if (request.getRole() == Role.TPO) {
            throw new RuntimeException("TPO registration is not allowed!");
        }

        // Generate 6-digit OTP
        SecureRandom random = new SecureRandom();
        String otp = String.format("%06d", random.nextInt(1000000));

        // Create user
        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setStatus(UserStatus.PENDING);
        user.setEmailVerified(false);

        // Store hashed OTP and expiry time
        user.setVerificationOtpHash(passwordEncoder.encode(otp));
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

        // Save user
        User savedUser = userRepository.save(user);

        // Send OTP through email
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Email Verification OTP");
        message.setText(
            "Hello " + user.getName() + ",\n\n" +
            "Your email verification OTP is: " + otp + "\n\n" +
            "This OTP is valid for 5 minutes.\n\n" +
            "Thank you!"
        );

        mailSender.send(message);

        return new RegisterResponse(
            savedUser.getId(),
            savedUser.getEmail(),
            "Registration successful. Please check your email for the OTP."
        );
    }


@Override
@Transactional
public String verifyEmail(String email, String otp) {

    // Find user by email
    User user = userRepository.findByEmail(
        email.trim().toLowerCase()
    ).orElseThrow(() ->
        new RuntimeException("User not found!")
    );

    // Check whether email is already verified
    if (user.isEmailVerified()) {
        throw new RuntimeException("Email is already verified!");
    }

    // Check whether OTP exists
    if (user.getVerificationOtpHash() == null ||
        user.getOtpExpiry() == null) {

        throw new RuntimeException("OTP not found. Please register again!");
    }

    // Check OTP expiry
    if (LocalDateTime.now().isAfter(user.getOtpExpiry())) {
        throw new RuntimeException("OTP has expired!");
    }

    // Verify OTP
    if (!passwordEncoder.matches(
            otp,
            user.getVerificationOtpHash())) {

        throw new RuntimeException("Invalid OTP!");
    }

    // Activate user account
    user.setEmailVerified(true);
    user.setStatus(UserStatus.ACTIVE);

    // Clear OTP after successful verification
    user.setVerificationOtpHash(null);
    user.setOtpExpiry(null);

    userRepository.save(user);

    return "Email verified successfully! Your account is now active.";
}

}
