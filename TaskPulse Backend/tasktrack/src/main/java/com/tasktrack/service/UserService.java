package com.tasktrack.service;

import com.tasktrack.dto.DashboardDtos;
import com.tasktrack.entity.User;
import com.tasktrack.repository.TaskRepository;
import com.tasktrack.repository.TimeEntryRepository;
import com.tasktrack.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TimeEntryRepository timeEntryRepository;

    public UserService(UserRepository userRepository, TaskRepository taskRepository,
                       TimeEntryRepository timeEntryRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.timeEntryRepository = timeEntryRepository;
    }

    public List<DashboardDtos.UserWithStats> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(u -> {
            long taskCount = taskRepository.countByAssignedUserId(u.getId());
            Integer totalMinutes = timeEntryRepository.sumDurationByUserId(u.getId());
            double totalHours = (totalMinutes != null ? totalMinutes : 0) / 60.0;
            return new DashboardDtos.UserWithStats(
                    u.getId(), u.getName(), u.getEmail(), u.getRole(), taskCount, totalHours);
        }).collect(Collectors.toList());
    }
}
