package com.smarthire.specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.smarthire.entity.Job;
import com.smarthire.entity.JobType;

import jakarta.persistence.criteria.Predicate;

public class JobSpecification {

    public static Specification<Job> filterJobs(
            String location,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            Integer minExperience,
            Integer maxExperience,
            JobType jobType,
            Long companyId) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (location != null && !location.isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("location")),
                        "%" + location.trim().toLowerCase() + "%"
                    )
                );
            }

            if (minSalary != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("salary"), minSalary
                    )
                );
            }

            if (maxSalary != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("salary"), maxSalary
                    )
                );
            }

            if (minExperience != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("experienceRequired"), minExperience
                    )
                );
            }

            if (maxExperience != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("experienceRequired"), maxExperience
                    )
                );
            }

            if (jobType != null) {
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("jobType"), jobType
                    )
                );
            }

            if (companyId != null) {
                predicates.add(
                    criteriaBuilder.equal(
                        root.get("company").get("id"), companyId
                    )
                );
            }

            return criteriaBuilder.and(
                predicates.toArray(new Predicate[0])
            );
        };
    }
}