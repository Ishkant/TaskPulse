package com.tasktrack.controller;

import com.tasktrack.dto.ApiResponse;
import com.tasktrack.dto.TaskDtos;
import com.tasktrack.entity.User;
import com.tasktrack.enums.Priority;
import com.tasktrack.enums.TaskStatus;
import com.tasktrack.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<TaskDtos.PagedTaskResponse>> getTasks(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {

        String[] sortParts = sort.split(",");
        String sortField = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(ApiResponse.ok("Tasks fetched",
                taskService.getTasks(currentUser, status, priority, projectId, pageable)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> createTask(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody TaskDtos.TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Task created successfully", taskService.createTask(currentUser, request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> updateTask(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @RequestBody TaskDtos.TaskRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Task updated successfully",
                taskService.updateTask(currentUser, id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.ok("Task deleted successfully", null));
    }
}
