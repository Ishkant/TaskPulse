package com.tasktrack.service;

import com.tasktrack.dto.DashboardDtos;
import com.tasktrack.dto.TimeEntryDtos;
import com.tasktrack.entity.TimeEntry;
import com.tasktrack.entity.User;
import com.tasktrack.enums.Role;
import com.tasktrack.enums.TaskStatus;
import com.tasktrack.repository.TaskRepository;
import com.tasktrack.repository.TimeEntryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final TaskRepository taskRepository;
    private final TimeEntryRepository timeEntryRepository;

    public DashboardService(TaskRepository taskRepository, TimeEntryRepository timeEntryRepository) {
        this.taskRepository = taskRepository;
        this.timeEntryRepository = timeEntryRepository;
    }

    public DashboardDtos.DashboardStats getStats(User currentUser) {
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        Long userId = currentUser.getId();

        DashboardDtos.DashboardStats stats = new DashboardDtos.DashboardStats();

        if (isAdmin) {
            stats.setTotalTasks(taskRepository.count());
            stats.setCompletedTasks(taskRepository.countByStatus(TaskStatus.DONE));
            stats.setInProgressTasks(taskRepository.countByStatus(TaskStatus.IN_PROGRESS));
            stats.setTodoTasks(taskRepository.countByStatus(TaskStatus.TODO));
            stats.setOverdueTasks(taskRepository.countOverdueTasks(LocalDate.now()));

            stats.setTasksByStatus(List.of(
                    new DashboardDtos.StatusCount("To Do", taskRepository.countByStatus(TaskStatus.TODO)),
                    new DashboardDtos.StatusCount("In Progress", taskRepository.countByStatus(TaskStatus.IN_PROGRESS)),
                    new DashboardDtos.StatusCount("Done", taskRepository.countByStatus(TaskStatus.DONE))
            ));

            List<Object[]> byProject = taskRepository.countTasksGroupedByProject();
            stats.setTasksByProject(byProject.stream()
                    .map(row -> new DashboardDtos.ProjectTaskCount((String) row[0], ((Number) row[1]).longValue()))
                    .collect(Collectors.toList()));
        } else {
            stats.setTotalTasks(taskRepository.countByAssignedUserId(userId));
            stats.setCompletedTasks(taskRepository.countByStatusAndAssignedUserId(TaskStatus.DONE, userId));
            stats.setInProgressTasks(taskRepository.countByStatusAndAssignedUserId(TaskStatus.IN_PROGRESS, userId));
            stats.setTodoTasks(taskRepository.countByStatusAndAssignedUserId(TaskStatus.TODO, userId));
            stats.setOverdueTasks(taskRepository.countOverdueTasksByUser(LocalDate.now(), userId));

            stats.setTasksByStatus(List.of(
                    new DashboardDtos.StatusCount("To Do", taskRepository.countByStatusAndAssignedUserId(TaskStatus.TODO, userId)),
                    new DashboardDtos.StatusCount("In Progress", taskRepository.countByStatusAndAssignedUserId(TaskStatus.IN_PROGRESS, userId)),
                    new DashboardDtos.StatusCount("Done", taskRepository.countByStatusAndAssignedUserId(TaskStatus.DONE, userId))
            ));

            List<Object[]> byProject = taskRepository.countTasksGroupedByProjectForUser(userId);
            stats.setTasksByProject(byProject.stream()
                    .map(row -> new DashboardDtos.ProjectTaskCount((String) row[0], ((Number) row[1]).longValue()))
                    .collect(Collectors.toList()));
        }

        Optional<TimeEntry> activeTimer = timeEntryRepository.findByUserIdAndEndTimeIsNull(userId);
        activeTimer.ifPresent(te -> stats.setActiveTimer(new TimeEntryDtos.TimeEntryResponse(
                te.getId(), te.getTask().getId(), te.getTask().getTitle(),
                te.getUser().getId(), te.getStartTime(), te.getEndTime(), te.getDuration()
        )));

        return stats;
    }
}
