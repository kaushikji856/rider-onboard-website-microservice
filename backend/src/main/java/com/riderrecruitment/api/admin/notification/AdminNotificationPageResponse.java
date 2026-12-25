package com.riderrecruitment.api.admin.notification;

import java.util.List;

public record AdminNotificationPageResponse(
        List<AdminNotificationResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
