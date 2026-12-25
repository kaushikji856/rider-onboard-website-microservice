package com.riderrecruitment.domain.application;

public enum VehicleType {
    BICYCLE,
    SCOOTER,
    MOTORCYCLE;

    public static VehicleType fromFormValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "bicycle" -> BICYCLE;
            case "scooter" -> SCOOTER;
            case "motorcycle" -> MOTORCYCLE;
            default -> null;
        };
    }
}
