package com.riderrecruitment.api.admin.application;

import java.util.List;

public record AdminApplicationPageResponse(
        List<AdminApplicationListItemResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
