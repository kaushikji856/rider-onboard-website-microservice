package com.riderrecruitment.domain.enquiry;

import com.riderrecruitment.domain.application.ApplicationFormCatalog;
import com.riderrecruitment.domain.application.MobileNumberRules;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class ServiceEnquiryRules {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private ServiceEnquiryRules() {
    }

    public static Map<String, String> validate(
            String serviceCategory,
            String serviceItem,
            String fullName,
            String company,
            String email,
            String countryCode,
            String mobileNumber,
            String message
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (!ServiceEnquiryCatalog.isEnquiryService(serviceCategory, serviceItem)) {
            errors.put("serviceItem", "Select a valid service.");
        }
        if (isBlank(fullName)) {
            errors.put("fullName", "Enter your full name.");
        } else if (fullName.trim().length() > 200) {
            errors.put("fullName", "Full name must be 200 characters or fewer.");
        }
        if (company != null && company.trim().length() > 200) {
            errors.put("company", "Company must be 200 characters or fewer.");
        }
        if (isBlank(email)) {
            errors.put("email", "Enter your email address.");
        } else if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            errors.put("email", "Enter a valid email address.");
        } else if (email.trim().length() > 320) {
            errors.put("email", "Email address must be 320 characters or fewer.");
        }
        String normalisedCountryCode = countryCode == null ? "" : countryCode.trim();
        if (!ApplicationFormCatalog.COUNTRY_CODES.contains(normalisedCountryCode)) {
            errors.put("countryCode", "Select a supported country code.");
        }
        String normalisedMobile = MobileNumberRules.normalise(mobileNumber);
        if (normalisedMobile.isBlank()) {
            errors.put("mobileNumber", "Enter your mobile number.");
        } else if (!normalisedCountryCode.isBlank()
                && ApplicationFormCatalog.COUNTRY_CODES.contains(normalisedCountryCode)
                && !MobileNumberRules.isValid(normalisedCountryCode, normalisedMobile)) {
            errors.put("mobileNumber", MobileNumberRules.invalidMessage(normalisedCountryCode));
        }
        if (isBlank(message)) {
            errors.put("message", "Enter a short message about this service.");
        } else if (message.trim().length() > 2000) {
            errors.put("message", "Message must be 2000 characters or fewer.");
        }
        return errors;
    }

    public static Map<String, String> validateReply(String reply) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(reply)) {
            errors.put("reply", "Enter a reply.");
        } else if (reply.trim().length() > 4000) {
            errors.put("reply", "Reply must be 4000 characters or fewer.");
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
