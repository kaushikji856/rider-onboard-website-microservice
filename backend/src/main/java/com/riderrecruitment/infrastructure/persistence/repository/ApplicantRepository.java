package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApplicantRepository extends JpaRepository<ApplicantEntity, UUID> {
}
