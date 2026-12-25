package com.riderrecruitment.infrastructure.persistence.entity;

import com.riderrecruitment.domain.application.ApplicationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "application_status_history")
public class ApplicationStatusHistoryEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 32)
    private ApplicationStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 32)
    private ApplicationStatus newStatus;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_admin_id")
    private AdminUserEntity changedByAdmin;

    protected ApplicationStatusHistoryEntity() {
    }

    public ApplicationStatusHistoryEntity(
            UUID id,
            ApplicationEntity application,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            Instant changedAt
    ) {
        this(id, application, previousStatus, newStatus, changedAt, null);
    }

    public ApplicationStatusHistoryEntity(
            UUID id,
            ApplicationEntity application,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            Instant changedAt,
            AdminUserEntity changedByAdmin
    ) {
        this.id = id;
        this.application = application;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
        this.changedByAdmin = changedByAdmin;
    }

    public UUID getId() {
        return id;
    }

    public ApplicationStatus getPreviousStatus() {
        return previousStatus;
    }

    public ApplicationStatus getNewStatus() {
        return newStatus;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public AdminUserEntity getChangedByAdmin() {
        return changedByAdmin;
    }
}
