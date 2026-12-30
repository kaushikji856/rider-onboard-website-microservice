package com.riderrecruitment.application.submission;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public record ApplicationSubmissionCommand(
        String fullLegalName,
        LocalDate dateOfBirth,
        String nationality,
        String countryCode,
        String mobileNumber,
        String email,
        String country,
        String city,
        String residentialAddress,
        String previousDeliveryExperience,
        String yearsOfExperience,
        String preferredWorkArrangement,
        String vehicleType,
        String drivingLicenceAvailability,
        Boolean consent,
        MultipartFile resume,
        MultipartFile profilePhoto,
        MultipartFile drivingLicenceDocument,
        List<MultipartFile> additionalDocuments,
        String preferredLanguage,
        String mobileVerificationToken
) {
}
