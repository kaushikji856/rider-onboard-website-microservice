package com.riderrecruitment.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "mobile_otp_challenges")
public class MobileOtpChallengeEntity {

    @Id
    private UUID id;

    @Column(name = "country_code", nullable = false, length = 8)
    private String countryCode;

    @Column(name = "mobile_number", nullable = false, length = 16)
    private String mobileNumber;

    @Column(name = "otp_hash", nullable = false, length = 128)
    private String otpHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "send_count", nullable = false)
    private int sendCount;

    @Column(name = "last_sent_at", nullable = false)
    private Instant lastSentAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "verification_token_hash", length = 128)
    private String verificationTokenHash;

    @Column(name = "verification_expires_at")
    private Instant verificationExpiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MobileOtpChallengeEntity() {
    }

    public MobileOtpChallengeEntity(
            UUID id,
            String countryCode,
            String mobileNumber,
            String otpHash,
            Instant expiresAt,
            Instant now
    ) {
        this.id = id;
        this.countryCode = countryCode;
        this.mobileNumber = mobileNumber;
        this.otpHash = otpHash;
        this.expiresAt = expiresAt;
        this.attemptCount = 0;
        this.sendCount = 1;
        this.lastSentAt = now;
        this.createdAt = now;
    }

    public UUID getId() {
        return id;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public int getSendCount() {
        return sendCount;
    }

    public Instant getLastSentAt() {
        return lastSentAt;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public String getVerificationTokenHash() {
        return verificationTokenHash;
    }

    public Instant getVerificationExpiresAt() {
        return verificationExpiresAt;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void recordFailedAttempt() {
        this.attemptCount += 1;
    }

    public void markVerified(String verificationTokenHash, Instant verificationExpiresAt, Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
        this.verificationTokenHash = verificationTokenHash;
        this.verificationExpiresAt = verificationExpiresAt;
    }

    public void markConsumed(Instant consumedAt) {
        this.consumedAt = consumedAt;
    }
}
