package com.academiaPortal.AcademiaPortal;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;
import com.academiaPortal.AcademiaPortal.entity.User;
import com.academiaPortal.AcademiaPortal.enums.UserStatus;
import com.academiaPortal.AcademiaPortal.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AcademiaPortalApplicationTests.MailConfiguration.class)
class AcademiaPortalApplicationTests {
    private static final String EMAIL = "student@example.com";
    private static final String PASSWORD = "TestPassword123!";
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TestMailSender mailSender;

    // No SMTP server or real Gmail credentials are needed to run these tests.
    @TestConfiguration
    static class MailConfiguration {
        @Bean TestMailSender testMailSender() { return new TestMailSender(); }
    }

    static class TestMailSender extends JavaMailSenderImpl {
        SimpleMailMessage lastMessage;
        boolean fail;

        @Override
        public void send(SimpleMailMessage message) {
            if (fail) throw new MailSendException("simulated failure");
            lastMessage = new SimpleMailMessage(message);
        }
    }

    @BeforeEach
    void clean() {
        users.deleteAll();
        mailSender.lastMessage = null;
        mailSender.fail = false;
    }

    private String credentials() {
        return "{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}";
    }

    private String registration(String role) {
        return "{\"name\":\"Test Student\",\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\",\"role\":\"" + role + "\"}";
    }

    private ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post("/api/auth/" + path).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String otpFromLastMail() {
        assertNotNull(mailSender.lastMessage);
        var matcher = Pattern.compile("verification code is: ([0-9]{6})").matcher(mailSender.lastMessage.getText());
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    private String register() throws Exception {
        postJson("register", registration("STUDENT")).andExpect(status().isOk());
        return otpFromLastMail();
    }

    private ResultActions verifyCode(String code) throws Exception {
        return postJson("verify-email", credentials().substring(0, credentials().length()-1)
            + ",\"otp\":\"" + code + "\"}");
    }

    @Test
    void completeRegistrationAndLoginSession() throws Exception {
        String otp = register();
        User pending = users.findByEmail(EMAIL).orElseThrow();
        assertFalse(pending.isEmailVerified());
        assertEquals(UserStatus.PENDING, pending.getStatus());
        assertNotEquals(otp, pending.getVerificationOtpHash());
        assertNotEquals(PASSWORD, pending.getPasswordHash());

        postJson("login", credentials()).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyCode(otp).andExpect(status().isOk());
        User activated = users.findByEmail(EMAIL).orElseThrow();
        assertTrue(activated.isEmailVerified());
        assertEquals(UserStatus.ACTIVE, activated.getStatus());
        assertNull(activated.getVerificationOtpHash());
        assertNull(activated.getOtpExpiry());
        verifyCode(otp).andExpect(status().isConflict());

        var result = postJson("login", credentials()).andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("STUDENT"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(EMAIL));
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongCodesArePersistedAndLocked() throws Exception {
        String otp = register();
        String wrongCode = otp.equals("000000") ? "111111" : "000000";
        for (int attempt = 1; attempt <= 5; attempt++) {
            verifyCode(wrongCode).andExpect(status().is(attempt < 5 ? 400 : 429));
        }
        assertEquals(5, users.findByEmail(EMAIL).orElseThrow().getOtpFailedAttempts());
        verifyCode(otp).andExpect(status().isTooManyRequests());
    }

    @Test
    void expiredOtpAndResendCooldown() throws Exception {
        register();
        postJson("resend-otp", credentials()).andExpect(status().isTooManyRequests());
        User user = users.findByEmail(EMAIL).orElseThrow();
        user.setOtpExpiry(LocalDateTime.now().minusMinutes(1));
        user.setOtpLastSentAt(LocalDateTime.now().minusMinutes(6));
        users.save(user);
        verifyCode("123456").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("OTP_EXPIRED"));
        postJson("resend-otp", credentials()).andExpect(status().isOk());
        verifyCode(otpFromLastMail()).andExpect(status().isOk());
    }

    @Test
    void publicTpoRegistrationAndInvalidPasswordAndCsrfAreRejected() throws Exception {
        postJson("register", registration("TPO")).andExpect(status().isBadRequest());
        register();
        postJson("login", "{\"email\":\"" + EMAIL + "\",\"password\":\"wrongPassword\"}")
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(credentials())).andExpect(status().isForbidden());
    }

    @Test
    void smtpFailureRollsBackRegistration() throws Exception {
        mailSender.fail = true;
        postJson("register", registration("RECRUITER")).andExpect(status().isServiceUnavailable());
        assertFalse(users.existsByEmail(EMAIL));
    }

    @Test
    void csrfTokenEndpointSupportsBrowserRequests() throws Exception {
        var csrfResult = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty()).andReturn();
        String json = csrfResult.getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");
        String header = JsonPath.read(json, "$.headerName");
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(post("/api/auth/register").session(session).header(header, token)
            .contentType(MediaType.APPLICATION_JSON).content(registration("RECRUITER")))
            .andExpect(status().isOk());
        assertEquals("RECRUITER", users.findByEmail(EMAIL).orElseThrow().getRole().name());
    }
}
