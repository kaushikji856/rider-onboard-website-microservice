package com.riderrecruitment.api.admin.analytics;

public record StatusCountResponse(
        String status,
        long count,
        double percentage
) {
}
