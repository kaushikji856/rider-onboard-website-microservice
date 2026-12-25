package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistoryEntity, UUID> {

    @EntityGraph(attributePaths = "changedByAdmin")
    List<ApplicationStatusHistoryEntity> findByApplication_IdOrderByChangedAtAsc(UUID applicationId);
}
