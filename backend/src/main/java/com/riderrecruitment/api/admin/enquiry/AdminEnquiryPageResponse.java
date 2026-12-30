package com.riderrecruitment.api.admin.enquiry;

import java.util.List;

public record AdminEnquiryPageResponse(
        List<AdminEnquiryListItemResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
