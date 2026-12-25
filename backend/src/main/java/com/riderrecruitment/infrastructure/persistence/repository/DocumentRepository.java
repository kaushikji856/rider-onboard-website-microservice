package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {

    List<DocumentEntity> findByApplication_Id(UUID applicationId);

    Optional<DocumentEntity> findByIdAndApplication_Id(UUID id, UUID applicationId);
}
