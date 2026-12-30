package com.riderrecruitment.application.enquiry;

import com.riderrecruitment.application.exception.DuplicateEnquiryReferenceException;
import com.riderrecruitment.application.exception.EnquiryValidationException;
import com.riderrecruitment.application.exception.MobileOtpException;
import com.riderrecruitment.application.otp.MobileOtpService;
import com.riderrecruitment.domain.application.MobileNumberRules;
import com.riderrecruitment.domain.enquiry.ServiceEnquiryRules;
import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryEntity;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryRepository;
import com.riderrecruitment.infrastructure.reference.RandomEnquiryReferenceGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ServiceEnquirySubmissionService {

    private static final int REFERENCE_ATTEMPTS = 8;

    private final ServiceEnquiryRepository enquiryRepository;
    private final RandomEnquiryReferenceGenerator referenceGenerator;
    private final MobileOtpService mobileOtpService;
    private final Clock clock;

    public ServiceEnquirySubmissionService(
            ServiceEnquiryRepository enquiryRepository,
            RandomEnquiryReferenceGenerator referenceGenerator,
            MobileOtpService mobileOtpService,
            Clock clock
    ) {
        this.enquiryRepository = enquiryRepository;
        this.referenceGenerator = referenceGenerator;
        this.mobileOtpService = mobileOtpService;
        this.clock = clock;
    }

    @Transactional
    public SubmittedEnquiry submit(ServiceEnquirySubmissionCommand command) {
        Map<String, String> errors = new LinkedHashMap<>(ServiceEnquiryRules.validate(
                command.serviceCategory(),
                command.serviceItem(),
                command.fullName(),
                command.company(),
                command.email(),
                command.countryCode(),
                command.mobileNumber(),
                command.message()
        ));
        if (!errors.isEmpty()) {
            throw new EnquiryValidationException(errors);
        }

        try {
            mobileOtpService.consume(
                    command.countryCode(),
                    command.mobileNumber(),
                    command.mobileVerificationToken()
            );
        } catch (MobileOtpException exception) {
            throw new EnquiryValidationException(exception.getErrors());
        }

        Instant now = Instant.now(clock);
        String language = normaliseLanguage(command.preferredLanguage());
        ServiceEnquiryEntity enquiry = new ServiceEnquiryEntity(
                UUID.randomUUID(),
                allocateReference(),
                command.serviceCategory().trim(),
                command.serviceItem().trim(),
                command.fullName().trim(),
                blankToNull(command.company()),
                command.email().trim(),
                command.countryCode().trim(),
                MobileNumberRules.normalise(command.mobileNumber()),
                command.message().trim(),
                language,
                now
        );
        enquiryRepository.save(enquiry);
        return new SubmittedEnquiry(enquiry.getEnquiryReference(), enquiry.getCreatedAt());
    }

    private String allocateReference() {
        for (int attempt = 0; attempt < REFERENCE_ATTEMPTS; attempt++) {
            String reference = referenceGenerator.nextReference();
            if (!enquiryRepository.existsByEnquiryReference(reference)) {
                return reference;
            }
        }
        throw new DuplicateEnquiryReferenceException();
    }

    private static String normaliseLanguage(String preferredLanguage) {
        if (preferredLanguage == null) {
            return "en";
        }
        String normalised = preferredLanguage.trim().toLowerCase();
        return "ar".equals(normalised) ? "ar" : "en";
    }

    private static String blankToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
