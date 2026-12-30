package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;
import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Repository
public class AdminEnquiryQueryRepository {

    private final EntityManager entityManager;

    public AdminEnquiryQueryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public AdminEnquirySearchResult search(AdminEnquirySearchCriteria criteria) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<ServiceEnquiryEntity> countRoot = countQuery.from(ServiceEnquiryEntity.class);
        countQuery.select(builder.count(countRoot));
        countQuery.where(predicates(builder, countRoot, criteria).toArray(Predicate[]::new));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        CriteriaQuery<ServiceEnquiryEntity> query = builder.createQuery(ServiceEnquiryEntity.class);
        Root<ServiceEnquiryEntity> root = query.from(ServiceEnquiryEntity.class);
        query.select(root);
        query.where(predicates(builder, root, criteria).toArray(Predicate[]::new));
        query.orderBy(order(builder, root, criteria));

        TypedQuery<ServiceEnquiryEntity> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(criteria.page() * criteria.size());
        typedQuery.setMaxResults(criteria.size());
        return new AdminEnquirySearchResult(typedQuery.getResultList(), total);
    }

    private List<Predicate> predicates(
            CriteriaBuilder builder,
            Root<ServiceEnquiryEntity> root,
            AdminEnquirySearchCriteria criteria
    ) {
        List<Predicate> predicates = new ArrayList<>();
        if (criteria.search() != null) {
            String like = "%" + criteria.search().toLowerCase(Locale.ROOT) + "%";
            predicates.add(builder.or(
                    builder.like(builder.lower(root.get("enquiryReference")), like),
                    builder.like(builder.lower(root.get("fullName")), like),
                    builder.like(builder.lower(root.get("email")), like),
                    builder.like(builder.lower(root.get("mobileNumber")), like),
                    builder.like(builder.lower(root.get("company")), like),
                    builder.like(builder.lower(root.get("serviceItem")), like)
            ));
        }
        if (criteria.status() != null) {
            predicates.add(builder.equal(root.get("status"), criteria.status()));
        }
        if (criteria.serviceCategory() != null) {
            predicates.add(builder.equal(root.get("serviceCategory"), criteria.serviceCategory()));
        }
        if (criteria.from() != null) {
            predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"), criteria.from()));
        }
        if (criteria.toExclusive() != null) {
            predicates.add(builder.lessThan(root.get("createdAt"), criteria.toExclusive()));
        }
        return predicates;
    }

    private Order order(
            CriteriaBuilder builder,
            Root<ServiceEnquiryEntity> root,
            AdminEnquirySearchCriteria criteria
    ) {
        var path = switch (criteria.sortField()) {
            case "enquiryReference" -> root.get("enquiryReference");
            case "fullName" -> root.get("fullName");
            case "status" -> root.get("status");
            default -> root.get("createdAt");
        };
        return criteria.ascending() ? builder.asc(path) : builder.desc(path);
    }

    public record AdminEnquirySearchCriteria(
            String search,
            ServiceEnquiryStatus status,
            String serviceCategory,
            Instant from,
            Instant toExclusive,
            int page,
            int size,
            String sortField,
            boolean ascending
    ) {
    }

    public record AdminEnquirySearchResult(List<ServiceEnquiryEntity> content, long totalElements) {
    }
}
