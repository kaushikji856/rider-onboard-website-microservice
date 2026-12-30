package com.riderrecruitment.infrastructure.persistence.entity;

import com.riderrecruitment.domain.enquiry.EnquiryReplyEmailStatus;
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
@Table(name = "service_enquiry_replies")
public class ServiceEnquiryReplyEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enquiry_id", nullable = false)
    private ServiceEnquiryEntity enquiry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_user_id", nullable = false)
    private AdminUserEntity adminUser;

    @Column(name = "reply_body", nullable = false, columnDefinition = "TEXT")
    private String replyBody;

    @Enumerated(EnumType.STRING)
    @Column(name = "email_status", nullable = false, length = 16)
    private EnquiryReplyEmailStatus emailStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ServiceEnquiryReplyEntity() {
    }

    public ServiceEnquiryReplyEntity(
            UUID id,
            ServiceEnquiryEntity enquiry,
            AdminUserEntity adminUser,
            String replyBody,
            EnquiryReplyEmailStatus emailStatus,
            Instant createdAt
    ) {
        this.id = id;
        this.enquiry = enquiry;
        this.adminUser = adminUser;
        this.replyBody = replyBody;
        this.emailStatus = emailStatus;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public ServiceEnquiryEntity getEnquiry() {
        return enquiry;
    }

    public AdminUserEntity getAdminUser() {
        return adminUser;
    }

    public String getReplyBody() {
        return replyBody;
    }

    public EnquiryReplyEmailStatus getEmailStatus() {
        return emailStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
