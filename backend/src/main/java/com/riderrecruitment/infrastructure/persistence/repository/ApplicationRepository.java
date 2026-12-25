package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<ApplicationEntity, UUID> {

    boolean existsByApplicationReference(String applicationReference);

    @EntityGraph(attributePaths = "applicant")
    Optional<ApplicationEntity> findByApplicationReference(String applicationReference);
}
