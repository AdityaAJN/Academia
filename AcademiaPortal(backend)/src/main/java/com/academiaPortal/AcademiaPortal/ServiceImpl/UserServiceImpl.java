package com.academiaPortal.AcademiaPortal.ServiceImpl;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.academiaPortal.AcademiaPortal.dto.LoginRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterRequest;
import com.academiaPortal.AcademiaPortal.dto.RegisterResponse;
import com.academiaPortal.AcademiaPortal.dto.UserSession;
import com.academiaPortal.AcademiaPortal.dto.VerifyEmailRequest;
import com.academiaPortal.AcademiaPortal.entity.User;
import com.academiaPortal.AcademiaPortal.enums.Role;
import com.academiaPortal.AcademiaPortal.enums.UserStatus;
import com.academiaPortal.AcademiaPortal.exception.AuthException;
import com.academiaPortal.AcademiaPortal.repository.UserRepository;
import com.academiaPortal.AcademiaPortal.service.UserService;

@Service
public class UserServiceImpl implements UserService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_OTP_ATTEMPTS = 5;
    private static final int MAX_EMAILS_PER_HOUR = 5;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String dummyPasswordHash;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           JavaMailSender mailSender, @Value("${spring.mail.username:}") String fromAddress) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.dummyPasswordHash = passwordEncoder.encode("not-a-real-account-password");
    }

    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        checkPasswordLength(request.getPassword());

        if (request.getRole() != Role.STUDENT && request.getRole() != Role.RECRUITER) {
            throw error(HttpStatus.BAD_REQUEST, "ROLE_NOT_ALLOWED", "Only students and recruiters may register.");
        }
        if (userRepository.existsByEmail(email)) {
            throw error(HttpStatus.CONFLICT, "EMAIL_REGISTERED",
                "Email already registered. Sign in to continue or request another OTP.");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setStatus(UserStatus.PENDING);
        user.setEmailVerified(false);

        String otp = issueOtp(user);
        User saved = userRepository.saveAndFlush(user);
        sendOtp(saved, otp); // A mail failure rolls back the pending registration.

        return new RegisterResponse(saved.getId(), saved.getEmail(), "OTP sent. Please verify your email.");
    }

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public String verifyEmail(VerifyEmailRequest request) {
        User user = requirePendingAccount(request.email(), request.password());
        LocalDateTime now = LocalDateTime.now();
        if (user.getVerificationOtpHash() == null || user.getOtpExpiry() == null
                || !now.isBefore(user.getOtpExpiry())) {
            throw error(HttpStatus.BAD_REQUEST, "OTP_EXPIRED", "OTP expired. Request another code.");
        }
        int attempts = count(user.getOtpFailedAttempts());
        if (attempts >= MAX_OTP_ATTEMPTS) {
            throw error(HttpStatus.TOO_MANY_REQUESTS, "OTP_ATTEMPTS_EXCEEDED", "Too many attempts. Request another code.");
        }
        if (!passwordEncoder.matches(request.otp(), user.getVerificationOtpHash())) {
            // Commit the failed attempt even though the HTTP response is an error.
            user.setOtpFailedAttempts(attempts + 1);
            if (attempts + 1 >= MAX_OTP_ATTEMPTS) {
                throw error(HttpStatus.TOO_MANY_REQUESTS, "OTP_ATTEMPTS_EXCEEDED", "Too many attempts. Request another code.");
            }
            throw error(HttpStatus.BAD_REQUEST, "INVALID_OTP",
                "Incorrect code. " + (MAX_OTP_ATTEMPTS - attempts - 1) + " attempts remaining.");
        }

        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        user.setVerificationOtpHash(null);
        user.setOtpExpiry(null);
        user.setOtpFailedAttempts(0);
        return "Email verified successfully. You can now sign in.";
    }

    @Override
    @Transactional
    public String resendOtp(LoginRequest request) {
        User user = requirePendingAccount(request.email(), request.password());
        LocalDateTime now = LocalDateTime.now();
        if (user.getOtpLastSentAt() != null && now.isBefore(user.getOtpLastSentAt().plusSeconds(60))) {
            throw error(HttpStatus.TOO_MANY_REQUESTS, "RESEND_COOLDOWN", "Please wait 60 seconds between email requests.");
        }
        if (user.getOtpSendWindowStart() != null && now.isBefore(user.getOtpSendWindowStart().plusHours(1))
                && count(user.getOtpSendCount()) >= MAX_EMAILS_PER_HOUR) {
            throw error(HttpStatus.TOO_MANY_REQUESTS, "RESEND_LIMIT", "Email limit reached. Try again later.");
        }

        String otp = issueOtp(user); // Replaces the old code only if email submission succeeds.
        sendOtp(user, otp);
        return "A new OTP has been sent to your email.";
    }

    @Override
    @Transactional(readOnly = true)
    public UserSession login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email())).orElse(null);
        verifyPassword(user, request.password());
        ensureActive(user);
        return UserSession.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserSession currentUser(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email)).orElseThrow(
            () -> error(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Sign in again."));
        ensureActive(user);
        return UserSession.from(user);
    }

    private User requirePendingAccount(String email, String password) {
        User user = userRepository.findByEmailForUpdate(normalizeEmail(email)).orElse(null);
        verifyPassword(user, password);
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw error(HttpStatus.FORBIDDEN, "ACCOUNT_BLOCKED", "Account is blocked.");
        }
        if (user.isEmailVerified() || user.getStatus() != UserStatus.PENDING) {
            throw error(HttpStatus.CONFLICT, "ACCOUNT_NOT_PENDING", "Account is not awaiting verification.");
        }
        return user;
    }

    private void verifyPassword(User user, String password) {
        checkPasswordLength(password);
        String hash = user == null ? dummyPasswordHash : user.getPasswordHash();
        boolean matches = passwordEncoder.matches(password, hash);
        if (user == null || !matches) {
            throw error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Incorrect email or password.");
        }
    }

    private void ensureActive(User user) {
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw error(HttpStatus.FORBIDDEN, "ACCOUNT_BLOCKED", "Account is blocked.");
        }
        if (!user.isEmailVerified()) {
            throw error(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", "Verify your email before signing in.");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw error(HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE", "Account is not active.");
        }
    }

    private String issueOtp(User user) {
        String otp = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        LocalDateTime now = LocalDateTime.now();
        user.setVerificationOtpHash(passwordEncoder.encode(otp));
        user.setOtpExpiry(now.plusMinutes(5));
        user.setOtpFailedAttempts(0);
        user.setOtpLastSentAt(now);
        if (user.getOtpSendWindowStart() == null || !now.isBefore(user.getOtpSendWindowStart().plusHours(1))) {
            user.setOtpSendWindowStart(now);
            user.setOtpSendCount(1);
        } else {
            user.setOtpSendCount(count(user.getOtpSendCount()) + 1);
        }
        return otp;
    }

    private void sendOtp(User user, String otp) {
        if (fromAddress.isBlank()) {
            throw error(HttpStatus.SERVICE_UNAVAILABLE, "EMAIL_UNAVAILABLE", "Email service is not configured. Contact the team.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail());
        message.setSubject("AcademiaConnect | Verify your email");
        message.setText("Hello " + user.getName() + ",\n\n"
            + "Your AcademiaConnect verification code is: " + otp + "\n\n"
            + "It expires in 5 minutes. Never share this code. "
            + "If you did not register, ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw error(HttpStatus.SERVICE_UNAVAILABLE, "EMAIL_UNAVAILABLE", "Could not send email. Please try again later.");
        }
    }

    private static void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Password must be at most 72 UTF-8 bytes.");
        }
    }

    private static int count(Integer n) { return n == null ? 0 : n; }
    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static AuthException error(HttpStatus status, String code, String message) {
        return new AuthException(status, code, message);
    }
}
