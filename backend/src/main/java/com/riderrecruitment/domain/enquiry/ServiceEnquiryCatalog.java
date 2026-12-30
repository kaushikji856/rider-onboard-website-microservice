package com.riderrecruitment.domain.enquiry;

import java.util.Map;
import java.util.Set;

public final class ServiceEnquiryCatalog {

    private static final Map<String, Set<String>> ITEMS = Map.of(
            "delivery", Set.of("fleet-management", "last-mile", "b2b-supply"),
            "environmental", Set.of(
                    "waste-permits",
                    "environmental-approvals",
                    "waste-management",
                    "compliance-assistance"
            ),
            "pro", Set.of(
                    "visa-services",
                    "qid-services",
                    "cr-renewal",
                    "labour-approvals",
                    "trade-licence",
                    "documentation"
            )
    );

    private ServiceEnquiryCatalog() {
    }

    public static boolean isEnquiryService(String category, String item) {
        if (category == null || item == null) {
            return false;
        }
        Set<String> items = ITEMS.get(category.trim());
        return items != null && items.contains(item.trim());
    }

    public static Set<String> categories() {
        return ITEMS.keySet();
    }
}
