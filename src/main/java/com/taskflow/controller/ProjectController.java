package com.taskflow.controller;

import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.dto.request.UpdateProjectRequest;
import com.taskflow.dto.response.ProjectResponse;
import com.taskflow.entity.Project;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectMapper projectMapper;

    // ==================== Доступно всем авторизованным ====================

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id,
                                                          @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(projectMapper.toResponse(projectService.getProjectById(id, userId)));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> searchProjects(@RequestParam String keyword,
                                                                @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(
                projectService.searchProjects(keyword, userId).stream().map(projectMapper::toResponse).toList()
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<ProjectResponse>> getMyProjects(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(
                projectService.getMyProjects(userId).stream().map(projectMapper::toResponse).toList()
        );
    }

    // ==================== MANAGER, ADMIN ====================

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request,
                                                         @AuthenticationPrincipal Long ownerId) {
        Project project = projectService.createProject(request.getName(), request.getDescription(), ownerId);
        return ResponseEntity.ok(projectMapper.toResponse(project));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateProjectRequest request,
                                                         @AuthenticationPrincipal Long editorId) {
        Project project = projectService.updateProject(id, request.getName(), request.getDescription(), editorId);
        return ResponseEntity.ok(projectMapper.toResponse(project));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id,
                                              @AuthenticationPrincipal Long requesterId) {
        projectService.deleteProject(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}