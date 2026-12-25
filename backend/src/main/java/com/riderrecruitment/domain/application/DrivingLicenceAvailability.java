package com.riderrecruitment.domain.application;

public enum DrivingLicenceAvailability {
    YES,
    NO,
    NOT_APPLICABLE;

    public static DrivingLicenceAvailability fromFormValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "yes" -> YES;
            case "no" -> NO;
            case "not-applicable" -> NOT_APPLICABLE;
            default -> null;
        };
    }
}
