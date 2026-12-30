package com.riderrecruitment.infrastructure.persistence.entity;

import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "service_enquiries")
public class ServiceEnquiryEntity {

    @Id
    private UUID id;

    @Column(name = "enquiry_reference", nullable = false, unique = true, length = 32)
    private String enquiryReference;

    @Column(name = "service_category", nullable = false, length = 64)
    private String serviceCategory;

    @Column(name = "service_item", nullable = false, length = 64)
    private String serviceItem;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(length = 200)
    private String company;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "country_code", nullable = false, length = 8)
    private String countryCode;

    @Column(name = "mobile_number", nullable = false, length = 16)
    private String mobileNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "preferred_language", length = 8)
    private String preferredLanguage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ServiceEnquiryStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ServiceEnquiryEntity() {
    }

    public ServiceEnquiryEntity(
            UUID id,
            String enquiryReference,
            String serviceCategory,
            String serviceItem,
            String fullName,
            String company,
            String email,
            String countryCode,
            String mobileNumber,
            String message,
            String preferredLanguage,
            Instant now
    ) {
        this.id = id;
        this.enquiryReference = enquiryReference;
        this.serviceCategory = serviceCategory;
        this.serviceItem = serviceItem;
        this.fullName = fullName;
        this.company = company;
        this.email = email;
        this.countryCode = countryCode;
        this.mobileNumber = mobileNumber;
        this.message = message;
        this.preferredLanguage = preferredLanguage;
        this.status = ServiceEnquiryStatus.NEW;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public String getEnquiryReference() {
        return enquiryReference;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public String getServiceItem() {
        return serviceItem;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCompany() {
        return company;
    }

    public String getEmail() {
        return email;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getMessage() {
        return message;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public ServiceEnquiryStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void markReplied(Instant now) {
        this.status = ServiceEnquiryStatus.REPLIED;
        this.updatedAt = now;
    }
}
