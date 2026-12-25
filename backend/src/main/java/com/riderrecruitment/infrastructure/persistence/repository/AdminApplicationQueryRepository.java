package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Repository
public class AdminApplicationQueryRepository {

    private final EntityManager entityManager;

    public AdminApplicationQueryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Map<ApplicationStatus, Long> countByStatus() {
        List<Object[]> rows = entityManager.createQuery(
                        "select a.applicationStatus, count(a) from ApplicationEntity a group by a.applicationStatus",
                        Object[].class
                )
                .getResultList();
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            counts.put(status, 0L);
        }
        for (Object[] row : rows) {
            counts.put((ApplicationStatus) row[0], (Long) row[1]);
        }
        return counts;
    }

    public long countAll() {
        return entityManager.createQuery("select count(a) from ApplicationEntity a", Long.class)
                .getSingleResult();
    }

    public AdminApplicationSearchResult search(AdminApplicationSearchCriteria criteria) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<ApplicationEntity> countRoot = countQuery.from(ApplicationEntity.class);
        Join<Object, Object> countApplicant = countRoot.join("applicant", JoinType.INNER);
        countQuery.select(builder.count(countRoot));
        countQuery.where(predicates(builder, countRoot, countApplicant, criteria).toArray(Predicate[]::new));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        CriteriaQuery<ApplicationEntity> query = builder.createQuery(ApplicationEntity.class);
        Root<ApplicationEntity> root = query.from(ApplicationEntity.class);
        Join<Object, Object> applicant = root.join("applicant", JoinType.INNER);
        root.fetch("applicant", JoinType.INNER);
        query.select(root).distinct(true);
        query.where(predicates(builder, root, applicant, criteria).toArray(Predicate[]::new));
        query.orderBy(order(builder, root, applicant, criteria));

        TypedQuery<ApplicationEntity> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(criteria.page() * criteria.size());
        typedQuery.setMaxResults(criteria.size());
        return new AdminApplicationSearchResult(typedQuery.getResultList(), total);
    }

    public ApplicationEntity findDetails(UUID applicationId) {
        List<ApplicationEntity> results = entityManager.createQuery(
                        """
                        select a from ApplicationEntity a
                        join fetch a.applicant
                        where a.id = :applicationId
                        """,
                        ApplicationEntity.class
                )
                .setParameter("applicationId", applicationId)
                .getResultList();
        return results.isEmpty() ? null : results.getFirst();
    }

    private List<Predicate> predicates(
            CriteriaBuilder builder,
            Root<ApplicationEntity> root,
            Join<Object, Object> applicant,
            AdminApplicationSearchCriteria criteria
    ) {
        List<Predicate> predicates = new ArrayList<>();
        if (criteria.status() != null) {
            predicates.add(builder.equal(root.get("applicationStatus"), criteria.status()));
        }
        if (criteria.fromInclusive() != null) {
            predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"), criteria.fromInclusive()));
        }
        if (criteria.toExclusive() != null) {
            predicates.add(builder.lessThan(root.get("createdAt"), criteria.toExclusive()));
        }
        if (criteria.search() != null) {
            String pattern = "%" + criteria.search().toLowerCase(Locale.ROOT) + "%";
            predicates.add(builder.or(
                    builder.like(builder.lower(root.get("applicationReference")), pattern),
                    builder.like(builder.lower(applicant.get("fullName")), pattern),
                    builder.like(builder.lower(applicant.get("mobileNumber")), pattern),
                    builder.like(builder.lower(applicant.get("city")), pattern),
                    builder.like(builder.lower(applicant.get("nationality")), pattern),
                    builder.like(builder.lower(applicant.get("email")), pattern)
            ));
        }
        return predicates;
    }

    private Order order(
            CriteriaBuilder builder,
            Root<ApplicationEntity> root,
            Join<Object, Object> applicant,
            AdminApplicationSearchCriteria criteria
    ) {
        var expression = switch (criteria.sortField()) {
            case "applicationReference" -> root.get("applicationReference");
            case "applicationStatus" -> root.get("applicationStatus");
            case "applicantName" -> applicant.get("fullName");
            case "city" -> applicant.get("city");
            case "nationality" -> applicant.get("nationality");
            default -> root.get("createdAt");
        };
        return criteria.ascending() ? builder.asc(expression) : builder.desc(expression);
    }

    public record AdminApplicationSearchCriteria(
            String search,
            ApplicationStatus status,
            Instant fromInclusive,
            Instant toExclusive,
            int page,
            int size,
            String sortField,
            boolean ascending
    ) {
    }

    public record AdminApplicationSearchResult(List<ApplicationEntity> content, long totalElements) {
    }
}
