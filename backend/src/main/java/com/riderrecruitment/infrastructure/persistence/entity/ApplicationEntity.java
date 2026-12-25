package com.riderrecruitment.infrastructure.persistence.entity;

import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "applications")
public class ApplicationEntity {

    @Id
    private UUID id;

    @Column(name = "application_reference", nullable = false, unique = true, length = 32)
    private String applicationReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false)
    private ApplicantEntity applicant;

    @Column(name = "delivery_experience", nullable = false)
    private boolean deliveryExperience;

    @Column(name = "years_of_experience", precision = 4, scale = 1)
    private BigDecimal yearsOfExperience;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_arrangement", nullable = false, length = 32)
    private WorkArrangement workArrangement;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 32)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    @Column(name = "driving_licence_available", nullable = false, length = 32)
    private DrivingLicenceAvailability drivingLicenceAvailable;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false, length = 32)
    private ApplicationStatus applicationStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected ApplicationEntity() {
    }

    public ApplicationEntity(
            UUID id,
            String applicationReference,
            ApplicantEntity applicant,
            boolean deliveryExperience,
            BigDecimal yearsOfExperience,
            WorkArrangement workArrangement,
            VehicleType vehicleType,
            DrivingLicenceAvailability drivingLicenceAvailable,
            ApplicationStatus applicationStatus,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.applicationReference = applicationReference;
        this.applicant = applicant;
        this.deliveryExperience = deliveryExperience;
        this.yearsOfExperience = yearsOfExperience;
        this.workArrangement = workArrangement;
        this.vehicleType = vehicleType;
        this.drivingLicenceAvailable = drivingLicenceAvailable;
        this.applicationStatus = applicationStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getApplicationReference() {
        return applicationReference;
    }

    public ApplicantEntity getApplicant() {
        return applicant;
    }

    public boolean isDeliveryExperience() {
        return deliveryExperience;
    }

    public BigDecimal getYearsOfExperience() {
        return yearsOfExperience;
    }

    public WorkArrangement getWorkArrangement() {
        return workArrangement;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public DrivingLicenceAvailability getDrivingLicenceAvailable() {
        return drivingLicenceAvailable;
    }

    public ApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public void changeStatus(ApplicationStatus nextStatus, Instant changedAt) {
        this.applicationStatus = nextStatus;
        this.updatedAt = changedAt;
    }
}
