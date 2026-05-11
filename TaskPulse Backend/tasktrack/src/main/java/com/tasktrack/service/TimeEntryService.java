package com.tasktrack.service;

import com.tasktrack.dto.TimeEntryDtos;
import com.tasktrack.entity.Task;
import com.tasktrack.entity.TimeEntry;
import com.tasktrack.entity.User;
import com.tasktrack.enums.Role;
import com.tasktrack.exception.ResourceNotFoundException;
import com.tasktrack.repository.TaskRepository;
import com.tasktrack.repository.TimeEntryRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final TaskRepository taskRepository;

    public TimeEntryService(TimeEntryRepository timeEntryRepository, TaskRepository taskRepository) {
        this.timeEntryRepository = timeEntryRepository;
        this.taskRepository = taskRepository;
    }

    public TimeEntryDtos.TimeEntryResponse startTimer(User currentUser, Long taskId) {
        Optional<TimeEntry> existing = timeEntryRepository.findByUserIdAndEndTimeIsNull(currentUser.getId());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("You already have an active timer. Stop it first.");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found", "TASK_NOT_FOUND"));
        TimeEntry entry = TimeEntry.builder()
                .task(task).user(currentUser).startTime(LocalDateTime.now()).build();
        entry = timeEntryRepository.save(entry);
        return toResponse(entry);
    }

    public TimeEntryDtos.TimeEntryResponse stopTimer(User currentUser, Long entryId) {
        TimeEntry entry = timeEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Time entry not found", "TIME_ENTRY_NOT_FOUND"));
        if (!entry.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied");
        }
        if (entry.getEndTime() != null) {
            throw new IllegalStateException("Timer is already stopped");
        }
        LocalDateTime endTime = LocalDateTime.now();
        int duration = (int) ChronoUnit.MINUTES.between(entry.getStartTime(), endTime);
        entry.setEndTime(endTime);
        entry.setDuration(duration);
        entry = timeEntryRepository.save(entry);
        return toResponse(entry);
    }

    public TimeEntryDtos.TimeEntryResponse getActiveTimer(User currentUser) {
        return timeEntryRepository.findByUserIdAndEndTimeIsNull(currentUser.getId())
                .map(this::toResponse).orElse(null);
    }

    public List<TimeEntryDtos.TimeEntryResponse> getTimeEntries(User currentUser, Long taskId, Role role) {
        List<TimeEntry> entries;
        if (role == Role.ADMIN) {
            entries = taskId != null
                    ? timeEntryRepository.findByTaskId(taskId)
                    : timeEntryRepository.findAllByOrderByStartTimeDesc();
        } else {
            entries = taskId != null
                    ? timeEntryRepository.findByUserIdAndTaskId(currentUser.getId(), taskId)
                    : timeEntryRepository.findByUserId(currentUser.getId());
        }
        return entries.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public TimeEntryDtos.TimeEntryResponse toResponse(TimeEntry entry) {
        return new TimeEntryDtos.TimeEntryResponse(
                entry.getId(),
                entry.getTask().getId(),
                entry.getTask().getTitle(),
                entry.getUser().getId(),
                entry.getStartTime(),
                entry.getEndTime(),
                entry.getDuration()
        );
    }
}
