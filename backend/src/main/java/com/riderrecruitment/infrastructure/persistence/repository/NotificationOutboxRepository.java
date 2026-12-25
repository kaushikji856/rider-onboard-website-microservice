package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.domain.notification.NotificationStatus;
import com.riderrecruitment.infrastructure.persistence.entity.NotificationOutboxEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutboxEntity, UUID> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<NotificationOutboxEntity> findByIdempotencyKey(String idempotencyKey);

    List<NotificationOutboxEntity> findByApplication_IdOrderByCreatedAtAsc(UUID applicationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select n from NotificationOutboxEntity n
            where n.status = :status
              and n.nextAttemptAt <= :now
            order by n.createdAt asc
            """)
    List<NotificationOutboxEntity> findClaimable(
            @Param("status") NotificationStatus status,
            @Param("now") Instant now,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "application")
    Page<NotificationOutboxEntity> findByStatus(NotificationStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "application")
    @Query("select n from NotificationOutboxEntity n")
    Page<NotificationOutboxEntity> findAllWithApplication(Pageable pageable);
}
