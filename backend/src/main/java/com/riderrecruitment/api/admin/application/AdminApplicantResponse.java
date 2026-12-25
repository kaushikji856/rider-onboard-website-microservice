package com.riderrecruitment.api.admin.application;

import java.time.LocalDate;

public record AdminApplicantResponse(
        String fullName,
        LocalDate dateOfBirth,
        String nationality,
        String mobileNumber,
        String email,
        String country,
        String city,
        String residentialAddress
) {
}
