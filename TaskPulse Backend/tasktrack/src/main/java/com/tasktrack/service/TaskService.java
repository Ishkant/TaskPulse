package com.tasktrack.service;

import com.tasktrack.dto.TaskDtos;
import com.tasktrack.entity.Project;
import com.tasktrack.entity.Task;
import com.tasktrack.entity.User;
import com.tasktrack.enums.Priority;
import com.tasktrack.enums.Role;
import com.tasktrack.enums.TaskStatus;
import com.tasktrack.exception.ResourceNotFoundException;
import com.tasktrack.repository.ProjectRepository;
import com.tasktrack.repository.TaskRepository;
import com.tasktrack.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public TaskDtos.PagedTaskResponse getTasks(User currentUser, TaskStatus status,
                                               Priority priority, Long projectId, Pageable pageable) {
        boolean isEmployee = currentUser.getRole() == Role.EMPLOYEE;
        Specification<Task> spec = TaskSpecification.filter(
                currentUser.getId(), status, priority, projectId, isEmployee);
        Page<Task> page = taskRepository.findAll(spec, pageable);
        return new TaskDtos.PagedTaskResponse(
                page.getContent().stream().map(this::toResponse).collect(Collectors.toList()),
                page.getTotalElements(), page.getTotalPages(), page.getNumber(), page.getSize()
        );
    }

    public TaskDtos.TaskResponse createTask(User currentUser, TaskDtos.TaskRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found", "PROJECT_NOT_FOUND"));

        User assignedUser = null;
        if (currentUser.getRole() == Role.EMPLOYEE) {
            assignedUser = currentUser;
        } else if (request.getAssignedUserId() != null) {
            assignedUser = userRepository.findById(request.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found", "USER_NOT_FOUND"));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .project(project)
                .assignedUser(assignedUser)
                .dueDate(request.getDueDate())
                .build();

        task = taskRepository.save(task);
        return toResponse(task);
    }

    public TaskDtos.TaskResponse updateTask(User currentUser, Long taskId, TaskDtos.TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found", "TASK_NOT_FOUND"));

        if (currentUser.getRole() == Role.EMPLOYEE) {
            boolean isOwner = task.getAssignedUser() != null &&
                    task.getAssignedUser().getId().equals(currentUser.getId());
            if (!isOwner) {
                throw new AccessDeniedException("Access denied");
            }
            if (request.getStatus() != null) {
                task.setStatus(request.getStatus());
            }
        } else {
            if (request.getTitle() != null) task.setTitle(request.getTitle());
            if (request.getDescription() != null) task.setDescription(request.getDescription());
            if (request.getStatus() != null) task.setStatus(request.getStatus());
            if (request.getPriority() != null) task.setPriority(request.getPriority());
            if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

            if (request.getProjectId() != null) {
                Project project = projectRepository.findById(request.getProjectId())
                        .orElseThrow(() -> new ResourceNotFoundException("Project not found", "PROJECT_NOT_FOUND"));
                task.setProject(project);
            }

            if (request.getAssignedUserId() != null) {
                User assignedUser = userRepository.findById(request.getAssignedUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found", "USER_NOT_FOUND"));
                task.setAssignedUser(assignedUser);
            } else {
                task.setAssignedUser(null);
            }
        }

        task = taskRepository.save(task);
        return toResponse(task);
    }

    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found", "TASK_NOT_FOUND");
        }
        taskRepository.deleteById(taskId);
    }

    public TaskDtos.TaskResponse toResponse(Task task) {
        return new TaskDtos.TaskResponse(
                task.getId(), task.getTitle(), task.getDescription(),
                task.getStatus(), task.getPriority(),
                task.getProject() != null ? task.getProject().getId() : null,
                task.getProject() != null ? task.getProject().getName() : null,
                task.getAssignedUser() != null ? task.getAssignedUser().getId() : null,
                task.getAssignedUser() != null ? task.getAssignedUser().getName() : null,
                task.getCreatedAt(), task.getDueDate()
        );
    }
}
