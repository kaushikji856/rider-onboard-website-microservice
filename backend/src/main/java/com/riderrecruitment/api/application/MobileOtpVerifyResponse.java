package com.riderrecruitment.api.application;

import java.time.Instant;

public record MobileOtpVerifyResponse(String verificationToken, Instant expiresAt) {
}
