package com.tasktrack.entity;

import com.tasktrack.enums.Priority;
import com.tasktrack.enums.TaskStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    public Task() {}

    public Task(Long id, String title, String description, TaskStatus status, Priority priority,
                Project project, User assignedUser, LocalDate createdAt, LocalDate dueDate) {
        this.id = id; this.title = title; this.description = description;
        this.status = status; this.priority = priority; this.project = project;
        this.assignedUser = assignedUser; this.createdAt = createdAt; this.dueDate = dueDate;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        if (status == null) status = TaskStatus.TODO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public User getAssignedUser() { return assignedUser; }
    public void setAssignedUser(User assignedUser) { this.assignedUser = assignedUser; }
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private String title, description; private TaskStatus status;
        private Priority priority; private Project project; private User assignedUser;
        private LocalDate createdAt, dueDate;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String t) { this.title = t; return this; }
        public Builder description(String d) { this.description = d; return this; }
        public Builder status(TaskStatus s) { this.status = s; return this; }
        public Builder priority(Priority p) { this.priority = p; return this; }
        public Builder project(Project p) { this.project = p; return this; }
        public Builder assignedUser(User u) { this.assignedUser = u; return this; }
        public Builder createdAt(LocalDate d) { this.createdAt = d; return this; }
        public Builder dueDate(LocalDate d) { this.dueDate = d; return this; }
        public Task build() { return new Task(id, title, description, status, priority, project, assignedUser, createdAt, dueDate); }
    }
}
