package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryReplyEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceEnquiryReplyRepository extends JpaRepository<ServiceEnquiryReplyEntity, UUID> {

    @EntityGraph(attributePaths = "adminUser")
    List<ServiceEnquiryReplyEntity> findByEnquiry_IdOrderByCreatedAtAsc(UUID enquiryId);
}
