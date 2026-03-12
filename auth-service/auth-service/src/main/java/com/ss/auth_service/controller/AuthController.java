package com.ss.auth_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ss.auth_service.service.EmailOtpSender;
import com.ss.auth_service.service.OtpService;
import com.ss.auth_service.service.JwtService;

@RestController
@RequestMapping("/api/auth")


public class AuthController {

    private final OtpService otpService;
    private final EmailOtpSender emailOtpSender;
    private final JwtService jwtService;

    public AuthController(OtpService otpService,
                          EmailOtpSender emailOtpSender,
                          JwtService jwtService) {
        this.otpService = otpService;
        this.emailOtpSender = emailOtpSender;
        this.jwtService = jwtService;
    }

    public static class SendOtpRequest {
        private String email;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class VerifyOtpRequest {
        private String email;
        private String otp;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getOtp() { return otp; }
        public void setOtp(String otp) { this.otp = otp; }
    }

    public static class VerifyOtpResponse {
        private String message;
        private String token;

        public VerifyOtpResponse(String message, String token) {
            this.message = message;
            this.token = token;
        }

        public String getMessage() { return message; }
        public String getToken() { return token; }
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody SendOtpRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        String otp = otpService.generateOtp(request.getEmail());
        emailOtpSender.sendOtp(request.getEmail(), otp);
        return ResponseEntity.ok("OTP sent to " + request.getEmail());
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getOtp() == null || request.getOtp().isBlank()) {
            return ResponseEntity.badRequest().body("Email and OTP are required");
        }
        boolean ok = otpService.verifyOtp(request.getEmail(), request.getOtp());
        if (ok) {
            String jwt = jwtService.generateToken(request.getEmail());
            return ResponseEntity.ok(new VerifyOtpResponse("OTP verified. Login success.", jwt));
        }
        return ResponseEntity.badRequest().body("Invalid or expired OTP");
    }
}
