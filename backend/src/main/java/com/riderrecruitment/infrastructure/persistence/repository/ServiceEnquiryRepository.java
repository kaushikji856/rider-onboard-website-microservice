package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;
import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ServiceEnquiryRepository extends JpaRepository<ServiceEnquiryEntity, UUID> {

    boolean existsByEnquiryReference(String enquiryReference);

    long countByStatus(ServiceEnquiryStatus status);
}
