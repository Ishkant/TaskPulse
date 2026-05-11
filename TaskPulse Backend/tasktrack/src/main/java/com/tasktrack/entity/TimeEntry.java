package com.tasktrack.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "time_entries")
public class TimeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "duration")
    private Integer duration;

    public TimeEntry() {}

    public TimeEntry(Long id, Task task, User user, LocalDateTime startTime, LocalDateTime endTime, Integer duration) {
        this.id = id; this.task = task; this.user = user;
        this.startTime = startTime; this.endTime = endTime; this.duration = duration;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private Task task; private User user;
        private LocalDateTime startTime, endTime; private Integer duration;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder task(Task t) { this.task = t; return this; }
        public Builder user(User u) { this.user = u; return this; }
        public Builder startTime(LocalDateTime t) { this.startTime = t; return this; }
        public Builder endTime(LocalDateTime t) { this.endTime = t; return this; }
        public Builder duration(Integer d) { this.duration = d; return this; }
        public TimeEntry build() { return new TimeEntry(id, task, user, startTime, endTime, duration); }
    }
}
