package com.taskflow.controller;

import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.Task;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    // ==================== Доступно всем авторизованным ====================

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id,
                                                    @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(taskMapper.toResponse(taskService.getTaskById(id, userId)));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable Long projectId,
                                                                @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(
                taskService.getTasksByProject(projectId, userId).stream().map(taskMapper::toResponse).toList()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<TaskResponse>> searchTasks(@RequestParam String keyword,
                                                          @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(
                taskService.searchTasks(keyword, userId).stream().map(taskMapper::toResponse).toList()
        );
    }

    // ==================== Все участники проекта ====================

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request,
                                                   @AuthenticationPrincipal Long reporterId) {
        Task task = taskService.createTask(
                request.getTitle(), request.getDescription(), null,
                request.getProjectId(), request.getAssigneeId(), reporterId
        );
        return ResponseEntity.ok(taskMapper.toResponse(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateTaskRequest request,
                                                   @AuthenticationPrincipal Long editorId) {
        Task task = taskService.updateTask(
                id, request.getTitle(), request.getDescription(),
                null, null, request.getAssigneeId(), editorId
        );
        return ResponseEntity.ok(taskMapper.toResponse(task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id,
                                           @AuthenticationPrincipal Long requesterId) {
        taskService.deleteTask(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}