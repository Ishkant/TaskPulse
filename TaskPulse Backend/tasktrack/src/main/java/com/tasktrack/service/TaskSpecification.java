package com.tasktrack.service;

import com.tasktrack.entity.Task;
import com.tasktrack.enums.Priority;
import com.tasktrack.enums.TaskStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TaskSpecification {

    public static Specification<Task> filter(Long userId, TaskStatus status, Priority priority,
                                              Long projectId, boolean isEmployee) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (isEmployee) {
                predicates.add(cb.equal(root.get("assignedUser").get("id"), userId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (projectId != null) {
                predicates.add(cb.equal(root.get("project").get("id"), projectId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
