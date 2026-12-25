package com.riderrecruitment.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "applicants")
public class ApplicantEntity {

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 100)
    private String nationality;

    @Column(name = "mobile_number", nullable = false, length = 32)
    private String mobileNumber;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(name = "residential_address", nullable = false, length = 500)
    private String residentialAddress;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "preferred_language", length = 8)
    private String preferredLanguage;

    protected ApplicantEntity() {
    }

    public ApplicantEntity(
            UUID id,
            String fullName,
            LocalDate dateOfBirth,
            String nationality,
            String mobileNumber,
            String email,
            String country,
            String city,
            String residentialAddress,
            Instant createdAt
    ) {
        this(id, fullName, dateOfBirth, nationality, mobileNumber, email, country, city, residentialAddress, createdAt, null);
    }

    public ApplicantEntity(
            UUID id,
            String fullName,
            LocalDate dateOfBirth,
            String nationality,
            String mobileNumber,
            String email,
            String country,
            String city,
            String residentialAddress,
            Instant createdAt,
            String preferredLanguage
    ) {
        this.id = id;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.nationality = nationality;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.country = country;
        this.city = city;
        this.residentialAddress = residentialAddress;
        this.createdAt = createdAt;
        this.preferredLanguage = preferredLanguage;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getNationality() {
        return nationality;
    }

    public String getEmail() {
        return email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getResidentialAddress() {
        return residentialAddress;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }
}
