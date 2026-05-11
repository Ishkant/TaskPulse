package com.tasktrack.controller;

import com.tasktrack.dto.ApiResponse;
import com.tasktrack.dto.ProjectDtos;
import com.tasktrack.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
@PreAuthorize("hasRole('ADMIN')")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectDtos.ProjectResponse>>> getAllProjects() {
        return ResponseEntity.ok(ApiResponse.ok("Projects fetched", projectService.getAllProjects()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> createProject(
            @Valid @RequestBody ProjectDtos.ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Project created successfully", projectService.createProject(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> updateProject(
            @PathVariable Long id, @Valid @RequestBody ProjectDtos.ProjectRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Project updated successfully",
                projectService.updateProject(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.ok("Project deleted successfully", null));
    }
}
