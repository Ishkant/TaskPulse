package com.tasktrack.service;

import com.tasktrack.dto.ProjectDtos;
import com.tasktrack.entity.Project;
import com.tasktrack.exception.ResourceNotFoundException;
import com.tasktrack.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<ProjectDtos.ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(p -> new ProjectDtos.ProjectResponse(
                        p.getId(), p.getName(), p.getDescription(), p.getCreatedAt(),
                        projectRepository.countTasksByProjectId(p.getId())))
                .collect(Collectors.toList());
    }

    public ProjectDtos.ProjectResponse createProject(ProjectDtos.ProjectRequest request) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        project = projectRepository.save(project);
        return new ProjectDtos.ProjectResponse(project.getId(), project.getName(),
                project.getDescription(), project.getCreatedAt(), 0L);
    }

    public ProjectDtos.ProjectResponse updateProject(Long id, ProjectDtos.ProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found", "PROJECT_NOT_FOUND"));
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project = projectRepository.save(project);
        return new ProjectDtos.ProjectResponse(project.getId(), project.getName(),
                project.getDescription(), project.getCreatedAt(),
                projectRepository.countTasksByProjectId(id));
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found", "PROJECT_NOT_FOUND");
        }
        projectRepository.deleteById(id);
    }
}
