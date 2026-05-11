package com.tasktrack.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "created_at")
    private LocalDate createdAt;

    public Project() {}

    public Project(Long id, String name, String description, LocalDate createdAt) {
        this.id = id; this.name = name; this.description = description; this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() { createdAt = LocalDate.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private String name, description; private LocalDate createdAt;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String n) { this.name = n; return this; }
        public Builder description(String d) { this.description = d; return this; }
        public Builder createdAt(LocalDate t) { this.createdAt = t; return this; }
        public Project build() { return new Project(id, name, description, createdAt); }
    }
}
