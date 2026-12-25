package com.riderrecruitment.api.admin.analytics;

import java.util.List;

public record AnalyticsFunnelResponse(
        AnalyticsPeriodResponse period,
        List<FunnelStageResponse> stages,
        long rejectedCount,
        Double rejectionRatePercent
) {
}
