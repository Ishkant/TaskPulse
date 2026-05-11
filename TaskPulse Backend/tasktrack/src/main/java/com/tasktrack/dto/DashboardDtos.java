package com.tasktrack.dto;

import com.tasktrack.enums.Role;
import java.util.List;

public class DashboardDtos {

    public static class StatusCount {
        private String name;
        private long value;
        public StatusCount() {}
        public StatusCount(String name, long value) { this.name = name; this.value = value; }
        public String getName() { return name; }
        public long getValue() { return value; }
    }

    public static class ProjectTaskCount {
        private String name;
        private long tasks;
        public ProjectTaskCount() {}
        public ProjectTaskCount(String name, long tasks) { this.name = name; this.tasks = tasks; }
        public String getName() { return name; }
        public long getTasks() { return tasks; }
    }

    public static class DashboardStats {
        private long totalTasks;
        private long completedTasks;
        private long inProgressTasks;
        private long todoTasks;
        private long overdueTasks;
        private TimeEntryDtos.TimeEntryResponse activeTimer;
        private List<StatusCount> tasksByStatus;
        private List<ProjectTaskCount> tasksByProject;

        public DashboardStats() {}
        public long getTotalTasks() { return totalTasks; }
        public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }
        public long getCompletedTasks() { return completedTasks; }
        public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }
        public long getInProgressTasks() { return inProgressTasks; }
        public void setInProgressTasks(long inProgressTasks) { this.inProgressTasks = inProgressTasks; }
        public long getTodoTasks() { return todoTasks; }
        public void setTodoTasks(long todoTasks) { this.todoTasks = todoTasks; }
        public long getOverdueTasks() { return overdueTasks; }
        public void setOverdueTasks(long overdueTasks) { this.overdueTasks = overdueTasks; }
        public TimeEntryDtos.TimeEntryResponse getActiveTimer() { return activeTimer; }
        public void setActiveTimer(TimeEntryDtos.TimeEntryResponse activeTimer) { this.activeTimer = activeTimer; }
        public List<StatusCount> getTasksByStatus() { return tasksByStatus; }
        public void setTasksByStatus(List<StatusCount> tasksByStatus) { this.tasksByStatus = tasksByStatus; }
        public List<ProjectTaskCount> getTasksByProject() { return tasksByProject; }
        public void setTasksByProject(List<ProjectTaskCount> tasksByProject) { this.tasksByProject = tasksByProject; }
    }

    public static class UserProductivity {
        private String name;
        private long completed;
        private long inProgress;
        private double hours;
        public UserProductivity() {}
        public UserProductivity(String name, long completed, long inProgress, double hours) {
            this.name = name; this.completed = completed; this.inProgress = inProgress; this.hours = hours;
        }
        public String getName() { return name; }
        public long getCompleted() { return completed; }
        public long getInProgress() { return inProgress; }
        public double getHours() { return hours; }
    }

    public static class ProjectStats {
        private String name;
        private long total;
        private long completed;
        public ProjectStats() {}
        public ProjectStats(String name, long total, long completed) {
            this.name = name; this.total = total; this.completed = completed;
        }
        public String getName() { return name; }
        public long getTotal() { return total; }
        public long getCompleted() { return completed; }
    }

    public static class ReportsData {
        private long totalTasks;
        private long completedTasks;
        private double totalHoursLogged;
        private List<UserProductivity> userProductivity;
        private List<ProjectStats> projectStats;

        public ReportsData() {}
        public long getTotalTasks() { return totalTasks; }
        public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }
        public long getCompletedTasks() { return completedTasks; }
        public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }
        public double getTotalHoursLogged() { return totalHoursLogged; }
        public void setTotalHoursLogged(double totalHoursLogged) { this.totalHoursLogged = totalHoursLogged; }
        public List<UserProductivity> getUserProductivity() { return userProductivity; }
        public void setUserProductivity(List<UserProductivity> userProductivity) { this.userProductivity = userProductivity; }
        public List<ProjectStats> getProjectStats() { return projectStats; }
        public void setProjectStats(List<ProjectStats> projectStats) { this.projectStats = projectStats; }
    }

    public static class UserWithStats {
        private Long id;
        private String name;
        private String email;
        private Role role;
        private long taskCount;
        private double totalHoursLogged;

        public UserWithStats() {}
        public UserWithStats(Long id, String name, String email, Role role, long taskCount, double totalHoursLogged) {
            this.id = id; this.name = name; this.email = email; this.role = role;
            this.taskCount = taskCount; this.totalHoursLogged = totalHoursLogged;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public Role getRole() { return role; }
        public long getTaskCount() { return taskCount; }
        public double getTotalHoursLogged() { return totalHoursLogged; }
    }
}
