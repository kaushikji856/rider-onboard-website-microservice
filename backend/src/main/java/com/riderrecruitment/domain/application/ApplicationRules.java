package com.riderrecruitment.domain.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class ApplicationRules {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[0-9]{6,14}$");
    private static final Pattern YEARS_PATTERN = Pattern.compile("^\\d+(\\.\\d+)?$");

    private ApplicationRules() {
    }

    public static Map<String, String> validate(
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
            LocalDate today
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (isBlank(fullLegalName)) {
            errors.put("fullLegalName", "Enter your full legal name.");
        } else if (fullLegalName.trim().length() > 200) {
            errors.put("fullLegalName", "Full legal name must be 200 characters or fewer.");
        }

        if (dateOfBirth == null) {
            errors.put("dateOfBirth", "Enter your date of birth.");
        } else if (dateOfBirth.isAfter(today)) {
            errors.put("dateOfBirth", "Enter a valid date of birth.");
        } else if (Period.between(dateOfBirth, today).getYears() < 18) {
            errors.put("dateOfBirth", "You must be 18 or older to apply.");
        }

        if (isBlank(nationality)) {
            errors.put("nationality", "Select your nationality.");
        } else if (!ApplicationFormCatalog.NATIONALITIES.contains(nationality.trim())) {
            errors.put("nationality", "Select a supported nationality.");
        }

        if (isBlank(countryCode) || !ApplicationFormCatalog.COUNTRY_CODES.contains(countryCode.trim())) {
            errors.put("countryCode", "Select a supported country code.");
        }

        String normalisedMobile = mobileNumber == null ? "" : mobileNumber.replaceAll("\\s+", "");
        if (normalisedMobile.isBlank()) {
            errors.put("mobileNumber", "Enter your mobile number.");
        } else if (!MOBILE_PATTERN.matcher(normalisedMobile).matches()) {
            errors.put("mobileNumber", "Enter a mobile number with 6 to 14 digits.");
        }

        if (isBlank(email)) {
            errors.put("email", "Enter your email address.");
        } else if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            errors.put("email", "Enter a valid email address.");
        } else if (email.trim().length() > 320) {
            errors.put("email", "Email address must be 320 characters or fewer.");
        }

        if (isBlank(country)) {
            errors.put("country", "Select your country.");
        } else if (!ApplicationFormCatalog.COUNTRIES.contains(country.trim())) {
            errors.put("country", "Select a supported country.");
        }

        if (isBlank(city)) {
            errors.put("city", "Enter your city.");
        } else if (city.trim().length() > 120) {
            errors.put("city", "City must be 120 characters or fewer.");
        }

        if (isBlank(residentialAddress)) {
            errors.put("residentialAddress", "Enter your current residential address.");
        } else if (residentialAddress.trim().length() > 500) {
            errors.put("residentialAddress", "Residential address must be 500 characters or fewer.");
        }

        Boolean deliveryExperience = parseYesNo(previousDeliveryExperience);
        if (deliveryExperience == null) {
            errors.put("previousDeliveryExperience", "Select whether you have delivery experience.");
        } else if (deliveryExperience) {
            if (isBlank(yearsOfExperience)) {
                errors.put("yearsOfExperience", "Enter your years of delivery experience.");
            } else if (!YEARS_PATTERN.matcher(yearsOfExperience.trim()).matches()) {
                errors.put("yearsOfExperience", "Enter years of experience as a number.");
            } else {
                BigDecimal years = new BigDecimal(yearsOfExperience.trim());
                if (years.compareTo(new BigDecimal("0.5")) < 0 || years.compareTo(new BigDecimal("50")) > 0) {
                    errors.put("yearsOfExperience", "Enter years of experience between 0.5 and 50.");
                }
            }
        }

        if (WorkArrangement.fromFormValue(preferredWorkArrangement) == null) {
            errors.put("preferredWorkArrangement", "Select a preferred work arrangement.");
        }

        VehicleType vehicle = VehicleType.fromFormValue(vehicleType);
        if (vehicle == null) {
            errors.put("vehicleType", "Select the vehicle you will use.");
        }

        DrivingLicenceAvailability licence = DrivingLicenceAvailability.fromFormValue(drivingLicenceAvailability);
        if (licence == null) {
            errors.put("drivingLicenceAvailability", "Select your driving licence availability.");
        } else if (vehicle != null && vehicle != VehicleType.BICYCLE && licence == DrivingLicenceAvailability.NOT_APPLICABLE) {
            errors.put(
                    "drivingLicenceAvailability",
                    "Not applicable is only available when the vehicle type is bicycle."
            );
        } else if (vehicle != null && vehicle != VehicleType.BICYCLE && licence == DrivingLicenceAvailability.NO) {
            errors.put(
                    "drivingLicenceAvailability",
                    "A valid driving licence is required for scooter and motorcycle applications."
            );
        }

        if (!Boolean.TRUE.equals(consent)) {
            errors.put("consent", "Confirm that you consent to personal data processing.");
        }

        return errors;
    }

    public static Boolean parseYesNo(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "yes" -> Boolean.TRUE;
            case "no" -> Boolean.FALSE;
            default -> null;
        };
    }

    public static String combinedMobileNumber(String countryCode, String mobileNumber) {
        return countryCode.trim() + mobileNumber.replaceAll("\\s+", "");
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
