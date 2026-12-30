package com.riderrecruitment.domain.application;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 24);

    @Test
    void acceptsACompleteAdultApplication() {
        Map<String, String> errors = validErrors();
        assertThat(errors).isEmpty();
    }

    @Test
    void rejectsUnderageApplicantsAndInvalidContactDetails() {
        Map<String, String> errors = ApplicationRules.validate(
                "Amina Rahman",
                LocalDate.of(2012, 1, 1),
                "Emirati",
                "+971",
                "12",
                "not-an-email",
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                "yes",
                "2",
                "full-time",
                "scooter",
                "yes",
                true,
                TODAY
        );

        assertThat(errors)
                .containsKeys("dateOfBirth", "mobileNumber", "email");
    }

    @Test
    void acceptsAValidQatarMobileNumber() {
        Map<String, String> errors = ApplicationRules.validate(
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Qatari",
                "+974",
                "33123456",
                "amina.rahman@example.com",
                "Qatar",
                "Doha",
                "West Bay",
                "yes",
                "2.5",
                "full-time",
                "scooter",
                "yes",
                true,
                TODAY
        );

        assertThat(errors).isEmpty();
    }

    @Test
    void rejectsAQatarMobileNumberWithTheWrongLength() {
        Map<String, String> errors = ApplicationRules.validate(
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Qatari",
                "+974",
                "3312345",
                "amina.rahman@example.com",
                "Qatar",
                "Doha",
                "West Bay",
                "no",
                "",
                "part-time",
                "bicycle",
                "not-applicable",
                true,
                TODAY
        );

        assertThat(errors).containsEntry("mobileNumber", "Enter an 8-digit Qatar mobile number.");
    }

    @Test
    void requiresALicenceForMotorisedVehicles() {
        Map<String, String> errors = ApplicationRules.validate(
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Emirati",
                "+971",
                "501234567",
                "amina.rahman@example.com",
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                "no",
                "",
                "part-time",
                "motorcycle",
                "no",
                true,
                TODAY
        );

        assertThat(errors).containsKey("drivingLicenceAvailability");
    }

    private Map<String, String> validErrors() {
        return ApplicationRules.validate(
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Emirati",
                "+971",
                "501234567",
                "amina.rahman@example.com",
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                "yes",
                "2.5",
                "full-time",
                "scooter",
                "yes",
                true,
                TODAY
        );
    }
}
