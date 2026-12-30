package com.riderrecruitment.domain.application;

import java.util.Set;

public final class ApplicationFormCatalog {

    public static final Set<String> COUNTRY_CODES = Set.of(
            "+974", "+1", "+44", "+91", "+971", "+61", "+49", "+33", "+27"
    );

    public static final Set<String> COUNTRIES = Set.of(
            "Qatar",
            "United Arab Emirates",
            "United Kingdom",
            "United States",
            "India",
            "Canada",
            "Australia",
            "Germany",
            "France",
            "South Africa",
            "Other"
    );

    public static final Set<String> NATIONALITIES = Set.of(
            "Qatari",
            "Emirati",
            "British",
            "American",
            "Indian",
            "Canadian",
            "Australian",
            "German",
            "French",
            "South African",
            "Other"
    );

    private ApplicationFormCatalog() {
    }
}
