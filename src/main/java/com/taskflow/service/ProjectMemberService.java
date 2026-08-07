package com.taskflow.service;

import com.taskflow.entity.Project;
import com.taskflow.entity.ProjectMember;
import com.taskflow.entity.User;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.ProjectMemberRepository;
import com.taskflow.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;

    // ==================== Доступно всем авторизованным ====================

    public boolean isMember(Long projectId, Long userId) {
        return projectMemberRepository.existsById(new ProjectMember.ProjectMemberId(projectId, userId));
    }

    public List<ProjectMember> getProjectMembers(Long projectId) {
        return projectMemberRepository.findByProjectId(projectId);
    }

    // ==================== MANAGER, ADMIN ====================

    public ProjectMember addMember(Long projectId, Long userId, Long requesterId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.byId("Project", projectId));

        // Проверка прав: владелец проекта или ADMIN
        if (!project.getOwner().getId().equals(requesterId) &&
                userService.getUserById(requesterId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only project owner or ADMIN can add members");
        }

        if (isMember(projectId, userId)) {
            throw ConflictException.alreadyExists("ProjectMember", "user", userId.toString());
        }

        User user = userService.getUserById(userId);

        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(user)
                .build();

        return projectMemberRepository.save(member);
    }

    public void removeMember(Long projectId, Long userId, Long requesterId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.byId("Project", projectId));

        // Нельзя удалить владельца
        if (project.getOwner().getId().equals(userId)) {
            throw BadRequestException.accessDenied("cannot remove project owner");
        }

        // Проверка прав
        if (!project.getOwner().getId().equals(requesterId) &&
                userService.getUserById(requesterId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only project owner or ADMIN can remove members");
        }

        ProjectMember.ProjectMemberId id = new ProjectMember.ProjectMemberId(projectId, userId);
        if (!projectMemberRepository.existsById(id)) {
            throw ResourceNotFoundException.byField("ProjectMember", userId.toString());
        }

        projectMemberRepository.deleteById(id);
    }

    // ==================== ADMIN ====================

    public List<ProjectMember> getAllMembers() {
        return projectMemberRepository.findAll();
    }

    public List<ProjectMember> getMembersJoinedAfter(LocalDateTime date) {
        return projectMemberRepository.findByJoinedAtAfter(date);
    }
}