package com.riderrecruitment.application.otp;

import com.riderrecruitment.application.exception.MobileOtpException;
import com.riderrecruitment.domain.application.ApplicationFormCatalog;
import com.riderrecruitment.domain.application.MobileNumberRules;
import com.riderrecruitment.infrastructure.persistence.entity.MobileOtpChallengeEntity;
import com.riderrecruitment.infrastructure.persistence.repository.MobileOtpChallengeRepository;
import com.riderrecruitment.infrastructure.sms.SmsProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
public class MobileOtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final MobileOtpChallengeRepository challengeRepository;
    private final MobileOtpHasher hasher;
    private final SmsSender smsSender;
    private final SmsProperties smsProperties;
    private final Clock clock;

    public MobileOtpService(
            MobileOtpChallengeRepository challengeRepository,
            MobileOtpHasher hasher,
            SmsSender smsSender,
            SmsProperties smsProperties,
            Clock clock
    ) {
        this.challengeRepository = challengeRepository;
        this.hasher = hasher;
        this.smsSender = smsSender;
        this.smsProperties = smsProperties;
        this.clock = clock;
    }

    @Transactional
    public void send(String countryCode, String mobileNumber, String preferredLanguage) {
        if (!smsProperties.isEnabled()) {
            throw new MobileOtpException(
                    "Mobile verification is temporarily unavailable.",
                    Map.of("mobileOtp", "Mobile verification is temporarily unavailable.")
            );
        }

        String normalisedCountryCode = requireCountryCode(countryCode);
        String normalisedMobile = requireMobile(normalisedCountryCode, mobileNumber);
        Instant now = Instant.now(clock);

        challengeRepository.findFirstByCountryCodeAndMobileNumberOrderByCreatedAtDesc(
                normalisedCountryCode,
                normalisedMobile
        ).ifPresent(latest -> {
            if (latest.getLastSentAt().plus(smsProperties.getResendCooldown()).isAfter(now)) {
                throw new MobileOtpException(
                        "Wait before requesting another verification code.",
                        Map.of("mobileOtp", "Wait before requesting another verification code."),
                        true
                );
            }
        });

        long sendsInLastHour = challengeRepository.countByCountryCodeAndMobileNumberAndCreatedAtAfter(
                normalisedCountryCode,
                normalisedMobile,
                now.minusSeconds(3600)
        );
        if (sendsInLastHour >= smsProperties.getMaxSendsPerHour()) {
            throw new MobileOtpException(
                    "Too many verification codes were requested. Try again later.",
                    Map.of("mobileOtp", "Too many verification codes were requested. Try again later."),
                    true
            );
        }

        String otp = "%06d".formatted(RANDOM.nextInt(1_000_000));
        MobileOtpChallengeEntity challenge = new MobileOtpChallengeEntity(
                UUID.randomUUID(),
                normalisedCountryCode,
                normalisedMobile,
                hasher.hash(otpPayload(normalisedCountryCode, normalisedMobile, otp)),
                now.plus(smsProperties.getOtpTtl()),
                now
        );
        challengeRepository.save(challenge);
        smsSender.send(new SmsMessage(
                normalisedCountryCode + normalisedMobile,
                otpMessage(otp, preferredLanguage)
        ));
    }

    @Transactional
    public VerifiedMobile verify(String countryCode, String mobileNumber, String otp) {
        String normalisedCountryCode = requireCountryCode(countryCode);
        String normalisedMobile = requireMobile(normalisedCountryCode, mobileNumber);
        String normalisedOtp = otp == null ? "" : otp.trim();
        Instant now = Instant.now(clock);

        if (!normalisedOtp.matches("\\d{6}")) {
            throw new MobileOtpException(
                    "Enter the 6-digit verification code.",
                    Map.of("mobileOtp", "Enter the 6-digit verification code.")
            );
        }

        if (smsProperties.isDevBypassEnabled()
                && smsProperties.getDevBypassCode() != null
                && smsProperties.getDevBypassCode().equals(normalisedOtp)) {
            return issueBypassVerification(normalisedCountryCode, normalisedMobile, now);
        }

        MobileOtpChallengeEntity challenge = challengeRepository
                .findFirstByCountryCodeAndMobileNumberOrderByCreatedAtDesc(normalisedCountryCode, normalisedMobile)
                .orElseThrow(() -> new MobileOtpException(
                        "Request a verification code first.",
                        Map.of("mobileOtp", "Request a verification code first.")
                ));

        if (challenge.getConsumedAt() != null || challenge.getExpiresAt().isBefore(now)) {
            throw new MobileOtpException(
                    "The verification code has expired. Request a new code.",
                    Map.of("mobileOtp", "The verification code has expired. Request a new code.")
            );
        }
        if (challenge.getAttemptCount() >= smsProperties.getMaxVerifyAttempts()) {
            throw new MobileOtpException(
                    "Too many incorrect verification attempts. Request a new code.",
                    Map.of("mobileOtp", "Too many incorrect verification attempts. Request a new code."),
                    true
            );
        }
        if (!hasher.matches(otpPayload(normalisedCountryCode, normalisedMobile, normalisedOtp), challenge.getOtpHash())) {
            challenge.recordFailedAttempt();
            throw new MobileOtpException(
                    "The verification code is incorrect.",
                    Map.of("mobileOtp", "The verification code is incorrect.")
            );
        }

        return markVerified(challenge, now);
    }

    private VerifiedMobile issueBypassVerification(String countryCode, String mobileNumber, Instant now) {
        MobileOtpChallengeEntity challenge = new MobileOtpChallengeEntity(
                UUID.randomUUID(),
                countryCode,
                mobileNumber,
                hasher.hash(otpPayload(countryCode, mobileNumber, "bypass")),
                now.plus(smsProperties.getOtpTtl()),
                now
        );
        VerifiedMobile verified = markVerified(challenge, now);
        challengeRepository.save(challenge);
        return verified;
    }

    private VerifiedMobile markVerified(MobileOtpChallengeEntity challenge, Instant now) {
        String token = HexFormat.of().formatHex(randomBytes(32));
        Instant verificationExpiresAt = now.plus(smsProperties.getVerificationTtl());
        challenge.markVerified(hasher.hash(token), verificationExpiresAt, now);
        return new VerifiedMobile(token, verificationExpiresAt);
    }

    @Transactional
    public void consume(String countryCode, String mobileNumber, String verificationToken) {
        String normalisedCountryCode = countryCode == null ? "" : countryCode.trim();
        String normalisedMobile = MobileNumberRules.normalise(mobileNumber);
        Instant now = Instant.now(clock);

        if (verificationToken == null || verificationToken.isBlank()) {
            throw new MobileOtpException(
                    "Verify your mobile number with the OTP before continuing.",
                    Map.of("mobileOtp", "Verify your mobile number with the OTP before continuing.")
            );
        }

        MobileOtpChallengeEntity challenge = challengeRepository
                .findByVerificationTokenHash(hasher.hash(verificationToken.trim()))
                .orElseThrow(() -> new MobileOtpException(
                        "Verify your mobile number with the OTP before continuing.",
                        Map.of("mobileOtp", "Verify your mobile number with the OTP before continuing.")
                ));

        if (challenge.getConsumedAt() != null
                || challenge.getVerifiedAt() == null
                || challenge.getVerificationExpiresAt() == null
                || challenge.getVerificationExpiresAt().isBefore(now)
                || !challenge.getCountryCode().equals(normalisedCountryCode)
                || !challenge.getMobileNumber().equals(normalisedMobile)) {
            throw new MobileOtpException(
                    "Verify your mobile number with the OTP before continuing.",
                    Map.of("mobileOtp", "Verify your mobile number with the OTP before continuing.")
            );
        }

        challenge.markConsumed(now);
    }

    private String requireCountryCode(String countryCode) {
        String normalised = countryCode == null ? "" : countryCode.trim();
        if (!ApplicationFormCatalog.COUNTRY_CODES.contains(normalised)) {
            throw new MobileOtpException(
                    "Select a supported country code.",
                    Map.of("countryCode", "Select a supported country code.")
            );
        }
        return normalised;
    }

    private String requireMobile(String countryCode, String mobileNumber) {
        String normalised = MobileNumberRules.normalise(mobileNumber);
        if (normalised.isBlank()) {
            throw new MobileOtpException(
                    "Enter your mobile number.",
                    Map.of("mobileNumber", "Enter your mobile number.")
            );
        }
        if (!MobileNumberRules.isValid(countryCode, normalised)) {
            throw new MobileOtpException(
                    MobileNumberRules.invalidMessage(countryCode),
                    Map.of("mobileNumber", MobileNumberRules.invalidMessage(countryCode))
            );
        }
        return normalised;
    }

    private static String otpPayload(String countryCode, String mobileNumber, String otp) {
        return countryCode + ":" + mobileNumber + ":" + otp;
    }

    private static String otpMessage(String otp, String preferredLanguage) {
        if ("ar".equalsIgnoreCase(preferredLanguage)) {
            return "رمز التحقق أوكتا فليتس هو " + otp + ". صالح لمدة 5 دقائق.";
        }
        return "Your OctaFleets verification code is " + otp + ". It expires in 5 minutes.";
    }

    private static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    public record VerifiedMobile(String verificationToken, Instant expiresAt) {
    }
}
