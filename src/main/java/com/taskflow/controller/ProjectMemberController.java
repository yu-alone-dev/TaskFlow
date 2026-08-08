package com.taskflow.controller;

import com.taskflow.dto.response.ProjectMemberResponse;
import com.taskflow.mapper.ProjectMemberMapper;
import com.taskflow.service.ProjectMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;
    private final ProjectMemberMapper projectMemberMapper;

    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getMembers(@PathVariable Long projectId) {
        return ResponseEntity.ok(
                projectMemberService.getProjectMembers(projectId).stream().map(projectMemberMapper::toResponse).toList()
        );
    }

    @PostMapping("/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ProjectMemberResponse> addMember(@PathVariable Long projectId,
                                                           @PathVariable Long userId,
                                                           @AuthenticationPrincipal Long requesterId) {
        return ResponseEntity.ok(
                projectMemberMapper.toResponse(projectMemberService.addMember(projectId, userId, requesterId))
        );
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> removeMember(@PathVariable Long projectId,
                                             @PathVariable Long userId,
                                             @AuthenticationPrincipal Long requesterId) {
        projectMemberService.removeMember(projectId, userId, requesterId);
        return ResponseEntity.noContent().build();
    }
}