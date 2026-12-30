package com.riderrecruitment.domain.application;

import java.util.Map;
import java.util.regex.Pattern;

public final class MobileNumberRules {

    private static final Map<String, Pattern> PATTERNS = Map.of(
            "+974", Pattern.compile("^[3567]\\d{7}$"),
            "+971", Pattern.compile("^5\\d{8}$"),
            "+91", Pattern.compile("^[6-9]\\d{9}$"),
            "+1", Pattern.compile("^[2-9]\\d{9}$"),
            "+44", Pattern.compile("^7\\d{9}$"),
            "+61", Pattern.compile("^4\\d{8}$"),
            "+49", Pattern.compile("^1[5-7]\\d{8,9}$"),
            "+33", Pattern.compile("^[67]\\d{8}$"),
            "+27", Pattern.compile("^[6-8]\\d{8}$")
    );

    private static final Map<String, String> MESSAGES = Map.of(
            "+974", "Enter an 8-digit Qatar mobile number.",
            "+971", "Enter a 9-digit UAE mobile number starting with 5.",
            "+91", "Enter a 10-digit Indian mobile number.",
            "+1", "Enter a 10-digit US or Canadian mobile number.",
            "+44", "Enter a 10-digit UK mobile number starting with 7.",
            "+61", "Enter a 9-digit Australian mobile number starting with 4.",
            "+49", "Enter a valid German mobile number.",
            "+33", "Enter a 9-digit French mobile number.",
            "+27", "Enter a 9-digit South African mobile number."
    );

    private MobileNumberRules() {
    }

    public static String normalise(String mobileNumber) {
        if (mobileNumber == null) {
            return "";
        }
        return mobileNumber.replaceAll("\\D+", "");
    }

    public static boolean isValid(String countryCode, String mobileNumber) {
        Pattern pattern = PATTERNS.get(countryCode);
        return pattern != null && pattern.matcher(normalise(mobileNumber)).matches();
    }

    public static String invalidMessage(String countryCode) {
        return MESSAGES.getOrDefault(countryCode, "Enter a valid mobile number for the selected country code.");
    }
}
