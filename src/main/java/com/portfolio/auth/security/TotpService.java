package com.portfolio.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

@Service
public class TotpService {

    private static final int DIGITS = 6;
    private static final int PERIOD_SECONDS = 30;
    private static final int WINDOW_STEPS = 1;
    private static final String HMAC_SHA1 = "HmacSHA1";

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${portfolio.auth.2fa.issuer:DevPortfolio}")
    private String issuer;

    public String generateSecret() {
        byte[] bytes = new byte[20];
        secureRandom.nextBytes(bytes);
        return Base32Codec.encode(bytes);
    }

    public String buildOtpAuthUri(String username, String secret) {
        String encodedIssuer = urlEncode(issuer);
        String encodedUser = urlEncode(username);
        return "otpauth://totp/" + encodedIssuer + ":" + encodedUser
                + "?secret=" + secret
                + "&issuer=" + encodedIssuer
                + "&algorithm=SHA1&digits=" + DIGITS
                + "&period=" + PERIOD_SECONDS;
    }

    public boolean verifyCode(String secret, String code) {
        if (secret == null || secret.isBlank() || code == null) {
            return false;
        }

        String normalizedCode = code.replaceAll("\\s+", "");
        if (!normalizedCode.matches("\\d{6}")) {
            return false;
        }

        long currentStep = System.currentTimeMillis() / 1000L / PERIOD_SECONDS;
        for (int i = -WINDOW_STEPS; i <= WINDOW_STEPS; i++) {
            String generated = generateCode(secret, currentStep + i);
            if (generated.equals(normalizedCode)) {
                return true;
            }
        }
        return false;
    }

    private String generateCode(String secret, long timeStep) {
        byte[] key = Base32Codec.decode(secret);
        byte[] data = new byte[8];
        for (int i = 7; i >= 0; i--) {
            data[i] = (byte) (timeStep & 0xFF);
            timeStep >>= 8;
        }

        try {
            Mac mac = Mac.getInstance(HMAC_SHA1);
            mac.init(new SecretKeySpec(key, HMAC_SHA1));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);

            int otp = binary % (int) Math.pow(10, DIGITS);
            return String.format("%0" + DIGITS + "d", otp);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate TOTP code.", ex);
        }
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
