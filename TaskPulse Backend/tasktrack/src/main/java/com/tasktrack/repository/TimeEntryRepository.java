package com.tasktrack.repository;

import com.tasktrack.entity.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    Optional<TimeEntry> findByUserIdAndEndTimeIsNull(Long userId);

    List<TimeEntry> findByUserId(Long userId);

    List<TimeEntry> findByUserIdAndTaskId(Long userId, Long taskId);

    List<TimeEntry> findByTaskId(Long taskId);

    List<TimeEntry> findAllByOrderByStartTimeDesc();

    @Query("SELECT COALESCE(SUM(te.duration), 0) FROM TimeEntry te WHERE te.user.id = :userId AND te.duration IS NOT NULL")
    Integer sumDurationByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(te.duration), 0) FROM TimeEntry te WHERE te.duration IS NOT NULL AND (:userId IS NULL OR te.user.id = :userId) AND (:projectId IS NULL OR te.task.project.id = :projectId)")
    Integer sumDurationForReport(Long userId, Long projectId);

    @Query("SELECT te.user.name, COALESCE(SUM(te.duration), 0) FROM TimeEntry te WHERE te.duration IS NOT NULL GROUP BY te.user.id, te.user.name")
    List<Object[]> sumDurationGroupedByUser();
}
