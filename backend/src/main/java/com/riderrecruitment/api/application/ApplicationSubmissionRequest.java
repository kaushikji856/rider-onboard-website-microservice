package com.riderrecruitment.api.application;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class ApplicationSubmissionRequest {

    private String fullLegalName;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private String nationality;
    private String countryCode;
    private String mobileNumber;
    private String email;
    private String country;
    private String city;
    private String residentialAddress;
    private String previousDeliveryExperience;
    private String yearsOfExperience;
    private String preferredWorkArrangement;
    private String vehicleType;
    private String drivingLicenceAvailability;
    private Boolean consent;
    private String preferredLanguage;
    private String mobileVerificationToken;

    public String getFullLegalName() {
        return fullLegalName;
    }

    public void setFullLegalName(String fullLegalName) {
        this.fullLegalName = fullLegalName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getResidentialAddress() {
        return residentialAddress;
    }

    public void setResidentialAddress(String residentialAddress) {
        this.residentialAddress = residentialAddress;
    }

    public String getPreviousDeliveryExperience() {
        return previousDeliveryExperience;
    }

    public void setPreviousDeliveryExperience(String previousDeliveryExperience) {
        this.previousDeliveryExperience = previousDeliveryExperience;
    }

    public String getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(String yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getPreferredWorkArrangement() {
        return preferredWorkArrangement;
    }

    public void setPreferredWorkArrangement(String preferredWorkArrangement) {
        this.preferredWorkArrangement = preferredWorkArrangement;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getDrivingLicenceAvailability() {
        return drivingLicenceAvailability;
    }

    public void setDrivingLicenceAvailability(String drivingLicenceAvailability) {
        this.drivingLicenceAvailability = drivingLicenceAvailability;
    }

    public Boolean getConsent() {
        return consent;
    }

    public void setConsent(Boolean consent) {
        this.consent = consent;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getMobileVerificationToken() {
        return mobileVerificationToken;
    }

    public void setMobileVerificationToken(String mobileVerificationToken) {
        this.mobileVerificationToken = mobileVerificationToken;
    }
}
