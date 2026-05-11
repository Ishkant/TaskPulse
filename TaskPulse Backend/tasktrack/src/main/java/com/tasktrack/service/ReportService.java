package com.tasktrack.service;

import com.tasktrack.dto.DashboardDtos;
import com.tasktrack.repository.TaskRepository;
import com.tasktrack.repository.TimeEntryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final TaskRepository taskRepository;
    private final TimeEntryRepository timeEntryRepository;

    public ReportService(TaskRepository taskRepository, TimeEntryRepository timeEntryRepository) {
        this.taskRepository = taskRepository;
        this.timeEntryRepository = timeEntryRepository;
    }

    public DashboardDtos.ReportsData getReports(Long userId, Long projectId) {
        DashboardDtos.ReportsData data = new DashboardDtos.ReportsData();

        data.setTotalTasks(taskRepository.countForReport(userId, projectId));
        data.setCompletedTasks(taskRepository.countCompletedForReport(userId, projectId));

        Integer totalMinutes = timeEntryRepository.sumDurationForReport(userId, projectId);
        data.setTotalHoursLogged(totalMinutes != null ? totalMinutes / 60.0 : 0.0);

        // User productivity
        List<Object[]> userStats = taskRepository.getUserProductivityStats();
        Map<String, Long> hoursByUser = timeEntryRepository.sumDurationGroupedByUser()
                .stream().collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).longValue()
                ));

        data.setUserProductivity(userStats.stream().map(row -> {
            String name = (String) row[0];
            long completed = ((Number) row[1]).longValue();
            long inProgress = ((Number) row[2]).longValue();
            long minutes = hoursByUser.getOrDefault(name, 0L);
            return new DashboardDtos.UserProductivity(name, completed, inProgress, minutes / 60.0);
        }).collect(Collectors.toList()));

        // Project stats
        data.setProjectStats(taskRepository.getProjectStats().stream().map(row -> {
            String name = (String) row[0];
            long total = ((Number) row[1]).longValue();
            long completed = ((Number) row[2]).longValue();
            return new DashboardDtos.ProjectStats(name, total, completed);
        }).collect(Collectors.toList()));

        return data;
    }
}
