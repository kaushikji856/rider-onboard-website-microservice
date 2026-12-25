package com.riderrecruitment.api.admin.application;

import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record AdminApplicationDetailsResponse(
        UUID id,
        String applicationReference,
        ApplicationStatus applicationStatus,
        boolean deliveryExperience,
        BigDecimal yearsOfExperience,
        WorkArrangement workArrangement,
        VehicleType vehicleType,
        DrivingLicenceAvailability drivingLicenceAvailable,
        Instant submittedAt,
        Instant updatedAt,
        long version,
        Set<ApplicationStatus> allowedTransitions,
        AdminApplicantResponse applicant,
        List<AdminDocumentMetadataResponse> documents
) {
}
