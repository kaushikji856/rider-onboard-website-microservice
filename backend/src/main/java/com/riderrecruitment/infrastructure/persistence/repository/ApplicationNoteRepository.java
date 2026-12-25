package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.ApplicationNoteEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationNoteRepository extends JpaRepository<ApplicationNoteEntity, UUID> {

    @EntityGraph(attributePaths = "adminUser")
    List<ApplicationNoteEntity> findByApplication_IdOrderByCreatedAtAsc(UUID applicationId);

    @EntityGraph(attributePaths = {"adminUser", "application"})
    Optional<ApplicationNoteEntity> findByIdAndApplication_Id(UUID id, UUID applicationId);
}
