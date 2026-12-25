package com.riderrecruitment.domain.application;

public enum WorkArrangement {
    FULL_TIME,
    PART_TIME;

    public static WorkArrangement fromFormValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "full-time" -> FULL_TIME;
            case "part-time" -> PART_TIME;
            default -> null;
        };
    }
}
