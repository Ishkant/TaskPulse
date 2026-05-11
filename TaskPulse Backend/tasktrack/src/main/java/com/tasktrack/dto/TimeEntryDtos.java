package com.tasktrack.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class TimeEntryDtos {

    public static class StartTimerRequest {
        @NotNull(message = "Task ID is required")
        private Long taskId;

        public StartTimerRequest() {}
        public Long getTaskId() { return taskId; }
        public void setTaskId(Long taskId) { this.taskId = taskId; }
    }

    public static class TimeEntryResponse {
        private Long id;
        private Long taskId;
        private String taskTitle;
        private Long userId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer duration;

        public TimeEntryResponse() {}
        public TimeEntryResponse(Long id, Long taskId, String taskTitle, Long userId,
                                 LocalDateTime startTime, LocalDateTime endTime, Integer duration) {
            this.id = id; this.taskId = taskId; this.taskTitle = taskTitle;
            this.userId = userId; this.startTime = startTime; this.endTime = endTime; this.duration = duration;
        }
        public Long getId() { return id; }
        public Long getTaskId() { return taskId; }
        public String getTaskTitle() { return taskTitle; }
        public Long getUserId() { return userId; }
        public LocalDateTime getStartTime() { return startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public Integer getDuration() { return duration; }
    }
}
