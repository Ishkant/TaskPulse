package com.tasktrack.repository;

import com.tasktrack.entity.Task;
import com.tasktrack.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    Page<Task> findByAssignedUserId(Long userId, Pageable pageable);

    long countByStatus(TaskStatus status);
    long countByStatusAndAssignedUserId(TaskStatus status, Long userId);

    long countByAssignedUserId(Long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.dueDate < :today AND t.status != 'DONE'")
    long countOverdueTasks(LocalDate today);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.dueDate < :today AND t.status != 'DONE' AND t.assignedUser.id = :userId")
    long countOverdueTasksByUser(LocalDate today, Long userId);

    @Query("SELECT t.project.name, COUNT(t) FROM Task t GROUP BY t.project.name")
    List<Object[]> countTasksGroupedByProject();

    @Query("SELECT t.project.name, COUNT(t) FROM Task t WHERE t.assignedUser.id = :userId GROUP BY t.project.name")
    List<Object[]> countTasksGroupedByProjectForUser(Long userId);

    // For reports
    @Query("SELECT t.assignedUser.name, " +
           "SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) " +
           "FROM Task t WHERE t.assignedUser IS NOT NULL GROUP BY t.assignedUser.id, t.assignedUser.name")
    List<Object[]> getUserProductivityStats();

    @Query("SELECT t.project.name, COUNT(t), " +
           "SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END) " +
           "FROM Task t GROUP BY t.project.id, t.project.name")
    List<Object[]> getProjectStats();

    @Query("SELECT COUNT(t) FROM Task t WHERE (:userId IS NULL OR t.assignedUser.id = :userId) AND (:projectId IS NULL OR t.project.id = :projectId)")
    long countForReport(Long userId, Long projectId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.status = 'DONE' AND (:userId IS NULL OR t.assignedUser.id = :userId) AND (:projectId IS NULL OR t.project.id = :projectId)")
    long countCompletedForReport(Long userId, Long projectId);
}
