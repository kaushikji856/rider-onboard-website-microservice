package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.MobileOtpChallengeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface MobileOtpChallengeRepository extends JpaRepository<MobileOtpChallengeEntity, UUID> {

    Optional<MobileOtpChallengeEntity> findFirstByCountryCodeAndMobileNumberOrderByCreatedAtDesc(
            String countryCode,
            String mobileNumber
    );

    Optional<MobileOtpChallengeEntity> findByVerificationTokenHash(String verificationTokenHash);

    long countByCountryCodeAndMobileNumberAndCreatedAtAfter(
            String countryCode,
            String mobileNumber,
            Instant createdAt
    );
}
