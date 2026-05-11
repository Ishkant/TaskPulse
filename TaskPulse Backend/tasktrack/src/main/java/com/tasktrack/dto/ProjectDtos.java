package com.tasktrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class ProjectDtos {

    public static class ProjectRequest {
        @NotBlank(message = "Project name is required")
        @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
        private String name;

        @NotBlank(message = "Description is required")
        @Size(min = 2, max = 500, message = "Description must be 2-500 characters")
        private String description;

        public ProjectRequest() {}
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ProjectResponse {
        private Long id;
        private String name;
        private String description;
        private LocalDate createdAt;
        private Long taskCount;

        public ProjectResponse() {}
        public ProjectResponse(Long id, String name, String description, LocalDate createdAt, Long taskCount) {
            this.id = id; this.name = name; this.description = description;
            this.createdAt = createdAt; this.taskCount = taskCount;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public LocalDate getCreatedAt() { return createdAt; }
        public Long getTaskCount() { return taskCount; }
    }
}
