package com.ss.auth_service.service;


import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static class OtpEntry {
        String code;
        Instant expiresAt;
    }

    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public String generateOtp(String email) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpEntry entry = new OtpEntry();
        entry.code = code;
        entry.expiresAt = Instant.now().plusSeconds(300); // 5 minutes
        otpStore.put(email, entry);
        return code;
    }

    public boolean verifyOtp(String email, String code) {
        OtpEntry entry = otpStore.get(email);
        if (entry == null) return false;
        if (Instant.now().isAfter(entry.expiresAt)) {
            otpStore.remove(email);
            return false;
        }
        boolean ok = entry.code.equals(code);
        if (ok) {
            otpStore.remove(email);
        }
        return ok;
    }
}
