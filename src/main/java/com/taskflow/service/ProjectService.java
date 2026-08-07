package com.taskflow.service;

import com.taskflow.entity.Project;
import com.taskflow.entity.User;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ProjectMemberService projectMemberService;

    // ==================== Доступно всем авторизованным ====================

    public Project getProjectById(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.byId("Project", projectId));

        User user = userService.getUserById(userId);

        if (user.getRole() == User.Role.ADMIN) return project;
        if (project.getOwner().getId().equals(userId)) return project;
        if (projectMemberService.isMember(projectId, userId)) return project;

        throw BadRequestException.accessDenied("project not found or access denied");
    }

    public List<Project> searchProjects(String keyword, Long userId) {
        User user = userService.getUserById(userId);

        List<Project> all = new ArrayList<>(projectRepository.findByNameContainingIgnoreCase(keyword));
        all.addAll(projectRepository.findByDescriptionContainingIgnoreCase(keyword));
        all = all.stream().distinct().toList();

        if (user.getRole() == User.Role.ADMIN) return all;

        return all.stream()
                .filter(p -> p.getOwner().getId().equals(userId) || projectMemberService.isMember(p.getId(), userId))
                .toList();
    }

    public List<Project> getMyProjects(Long userId) {
        return projectRepository.findByOwnerId(userId);
    }

    // ==================== MANAGER, ADMIN ====================

    public Project createProject(String name, String description, Long ownerId) {
        if (name == null || name.isBlank() || name.length() < 3 || name.length() > 100) {
            throw BadRequestException.length("Project name", 3, 100);
        }
        if (description != null && description.length() > 500) {
            throw BadRequestException.length("Project description", 0, 500);
        }
        if (projectRepository.existsByName(name)) {
            throw ConflictException.alreadyExists("Project", "name", name);
        }

        User owner = userService.getUserById(ownerId);
        if (owner.getRole() == User.Role.USER) {
            throw BadRequestException.accessDenied("only MANAGER or ADMIN can create projects");
        }

        Project project = Project.builder()
                .name(name)
                .description(description)
                .owner(owner)
                .build();

        return projectRepository.save(project);
    }

    public Project updateProject(Long projectId, String name, String description, Long editorId) {
        Project project = getProjectById(projectId, editorId);

        if (!project.getOwner().getId().equals(editorId) &&
                userService.getUserById(editorId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only owner or ADMIN can edit project");
        }

        if (name != null) {
            if (name.isBlank() || name.length() < 3 || name.length() > 100) {
                throw BadRequestException.length("Project name", 3, 100);
            }
            if (!name.equals(project.getName()) && projectRepository.existsByName(name)) {
                throw ConflictException.alreadyExists("Project", "name", name);
            }
            project.setName(name);
        }

        if (description != null) {
            if (description.length() > 500) {
                throw BadRequestException.length("Project description", 0, 500);
            }
            project.setDescription(description);
        }

        return projectRepository.save(project);
    }

    public void deleteProject(Long projectId, Long requesterId) {
        Project project = getProjectById(projectId, requesterId);

        if (!project.getOwner().getId().equals(requesterId) &&
                userService.getUserById(requesterId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only owner or ADMIN can delete project");
        }

        projectRepository.delete(project);
    }

    // ==================== ADMIN ====================

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> getProjectsCreatedAfter(LocalDateTime date) {
        return projectRepository.findByCreatedAtAfter(date);
    }

    public List<Project> getRecentlyCreatedProjects() {
        return projectRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<Project> getProjectsUpdatedAfter(LocalDateTime date) {
        return projectRepository.findByUpdatedAtAfter(date);
    }

    public List<Project> getRecentlyUpdatedProjects() {
        return projectRepository.findTop10ByOrderByUpdatedAtDesc();
    }

    // Только для ADMIN: проекты конкретного пользователя
    public List<Project> getUserProjects(Long ownerId) {
        return projectRepository.findByOwnerId(ownerId);
    }
}