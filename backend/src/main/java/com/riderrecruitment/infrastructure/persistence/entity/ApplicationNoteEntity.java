package com.riderrecruitment.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "application_notes")
public class ApplicationNoteEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_user_id", nullable = false)
    private AdminUserEntity adminUser;

    @Column(nullable = false, length = 2000)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ApplicationNoteEntity() {
    }

    public ApplicationNoteEntity(
            UUID id,
            ApplicationEntity application,
            AdminUserEntity adminUser,
            String note,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.application = application;
        this.adminUser = adminUser;
        this.note = note;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public AdminUserEntity getAdminUser() {
        return adminUser;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void updateNote(String note, Instant updatedAt) {
        this.note = note;
        this.updatedAt = updatedAt;
    }
}
