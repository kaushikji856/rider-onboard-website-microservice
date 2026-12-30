package com.riderrecruitment.application.otp;

import com.riderrecruitment.security.SecurityProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class MobileOtpHasher {

    private final SecurityProperties securityProperties;

    public MobileOtpHasher(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public String hash(String value) {
        String secret = securityProperties.getJwtSecret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Mobile verification is not configured.");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Mobile verification is not configured.", exception);
        }
    }

    public boolean matches(String value, String expectedHash) {
        if (expectedHash == null || expectedHash.isBlank()) {
            return false;
        }
        byte[] actual = hash(value).getBytes(StandardCharsets.UTF_8);
        byte[] expected = expectedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }
}
