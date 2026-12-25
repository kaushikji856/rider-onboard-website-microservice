package com.riderrecruitment.api.admin.analytics;

import java.util.UUID;

public record AnalyticsAdministratorResponse(
        UUID id,
        String fullName
) {
}
