package com.tasktrack.controller;

import com.tasktrack.dto.ApiResponse;
import com.tasktrack.dto.TimeEntryDtos;
import com.tasktrack.entity.User;
import com.tasktrack.service.TimeEntryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/time-entries")
public class TimeEntryController {

    private final TimeEntryService timeEntryService;

    public TimeEntryController(TimeEntryService timeEntryService) {
        this.timeEntryService = timeEntryService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<TimeEntryDtos.TimeEntryResponse>> startTimer(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody TimeEntryDtos.StartTimerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Timer started", timeEntryService.startTimer(currentUser, request.getTaskId())));
    }

    @PostMapping("/stop/{id}")
    public ResponseEntity<ApiResponse<TimeEntryDtos.TimeEntryResponse>> stopTimer(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Timer stopped", timeEntryService.stopTimer(currentUser, id)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<TimeEntryDtos.TimeEntryResponse>> getActiveTimer(
            @AuthenticationPrincipal User currentUser) {
        TimeEntryDtos.TimeEntryResponse active = timeEntryService.getActiveTimer(currentUser);
        return ResponseEntity.ok(ApiResponse.ok(active != null ? "Active timer fetched" : "No active timer", active));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TimeEntryDtos.TimeEntryResponse>>> getTimeEntries(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) Long taskId) {
        return ResponseEntity.ok(ApiResponse.ok("Time entries fetched",
                timeEntryService.getTimeEntries(currentUser, taskId, currentUser.getRole())));
    }
}
