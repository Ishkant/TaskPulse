package com.tasktrack.dto;

import com.tasktrack.enums.Priority;
import com.tasktrack.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public class TaskDtos {

    public static class TaskRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 200, message = "Title must be 2-200 characters")
        private String title;

        @NotBlank(message = "Description is required")
        private String description;

        private TaskStatus status;
        private Priority priority;
        private Long projectId;
        private Long assignedUserId;
        private LocalDate dueDate;

        public TaskRequest() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public TaskStatus getStatus() { return status; }
        public void setStatus(TaskStatus status) { this.status = status; }
        public Priority getPriority() { return priority; }
        public void setPriority(Priority priority) { this.priority = priority; }
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
        public Long getAssignedUserId() { return assignedUserId; }
        public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    }

    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private TaskStatus status;
        private Priority priority;
        private Long projectId;
        private String projectName;
        private Long assignedUserId;
        private String assignedUserName;
        private LocalDate createdAt;
        private LocalDate dueDate;

        public TaskResponse() {}
        public TaskResponse(Long id, String title, String description, TaskStatus status,
                            Priority priority, Long projectId, String projectName,
                            Long assignedUserId, String assignedUserName,
                            LocalDate createdAt, LocalDate dueDate) {
            this.id = id; this.title = title; this.description = description;
            this.status = status; this.priority = priority; this.projectId = projectId;
            this.projectName = projectName; this.assignedUserId = assignedUserId;
            this.assignedUserName = assignedUserName; this.createdAt = createdAt; this.dueDate = dueDate;
        }
        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public TaskStatus getStatus() { return status; }
        public Priority getPriority() { return priority; }
        public Long getProjectId() { return projectId; }
        public String getProjectName() { return projectName; }
        public Long getAssignedUserId() { return assignedUserId; }
        public String getAssignedUserName() { return assignedUserName; }
        public LocalDate getCreatedAt() { return createdAt; }
        public LocalDate getDueDate() { return dueDate; }
    }

    public static class PagedTaskResponse {
        private List<TaskResponse> content;
        private long totalElements;
        private int totalPages;
        private int number;
        private int size;

        public PagedTaskResponse() {}
        public PagedTaskResponse(List<TaskResponse> content, long totalElements, int totalPages, int number, int size) {
            this.content = content; this.totalElements = totalElements;
            this.totalPages = totalPages; this.number = number; this.size = size;
        }
        public List<TaskResponse> getContent() { return content; }
        public long getTotalElements() { return totalElements; }
        public int getTotalPages() { return totalPages; }
        public int getNumber() { return number; }
        public int getSize() { return size; }
    }
}
