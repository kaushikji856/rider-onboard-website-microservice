package com.riderrecruitment.api.admin.analytics;

public record TrendPointResponse(
        String bucketStart,
        long count
) {
}
