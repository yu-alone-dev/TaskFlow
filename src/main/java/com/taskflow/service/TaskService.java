package com.taskflow.service;

import com.taskflow.entity.*;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ProjectMemberService projectMemberService;

    // ==================== Доступно всем авторизованным ====================

    public Task getTaskById(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> ResourceNotFoundException.byId("Task", taskId));

        User user = userService.getUserById(userId);

        if (user.getRole() == User.Role.ADMIN) return task;
        if (task.getReporter().getId().equals(userId)) return task;
        if (task.getAssignee() != null && task.getAssignee().getId().equals(userId)) return task;
        if (projectMemberService.isMember(task.getProject().getId(), userId)) return task;

        throw BadRequestException.accessDenied("task not found or access denied");
    }

    public List<Task> getTasksByProject(Long projectId, Long userId) {
        if (!projectMemberService.isMember(projectId, userId) &&
                userService.getUserById(userId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("access denied");
        }
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> searchTasks(String keyword, Long userId) {
        User user = userService.getUserById(userId);
        List<Task> tasks = taskRepository.findByTitleContainingIgnoreCase(keyword);

        if (user.getRole() == User.Role.ADMIN) return tasks;

        return tasks.stream()
                .filter(t -> t.getReporter().getId().equals(userId) ||
                        (t.getAssignee() != null && t.getAssignee().getId().equals(userId)) ||
                        projectMemberService.isMember(t.getProject().getId(), userId))
                .toList();
    }

    // ==================== MANAGER, ADMIN ====================

    public Task createTask(String title, String description, Task.TaskPriority priority,
                           Long projectId, Long assigneeId, Long reporterId) {
        if (title == null || title.isBlank() || title.length() < 3 || title.length() > 200) {
            throw BadRequestException.length("Task title", 3, 200);
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.byId("Project", projectId));

        User reporter = userService.getUserById(reporterId);

        if (!projectMemberService.isMember(projectId, reporterId) &&
                reporter.getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only project members can create tasks");
        }

        Task task = Task.builder()
                .title(title)
                .description(description)
                .status(Task.TaskStatus.NEW)
                .priority(priority != null ? priority : Task.TaskPriority.MEDIUM)
                .project(project)
                .reporter(reporter)
                .build();

        if (assigneeId != null) {
            User assignee = userService.getUserById(assigneeId);
            if (!projectMemberService.isMember(projectId, assigneeId) &&
                    assignee.getRole() != User.Role.ADMIN) {
                throw BadRequestException.accessDenied("assignee must be a project member");
            }
            task.setAssignee(assignee);
        }

        return taskRepository.save(task);
    }

    public Task updateTask(Long taskId, String title, String description,
                           Task.TaskStatus status, Task.TaskPriority priority,
                           Long assigneeId, Long editorId) {
        Task task = getTaskById(taskId, editorId);

        if (title != null) {
            if (title.isBlank() || title.length() < 3 || title.length() > 200) {
                throw BadRequestException.length("Task title", 3, 200);
            }
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (status != null) {
            task.setStatus(status);
        }
        if (priority != null) {
            task.setPriority(priority);
        }
        if (assigneeId != null) {
            User assignee = userService.getUserById(assigneeId);
            task.setAssignee(assignee);
        }

        return taskRepository.save(task);
    }

    public void deleteTask(Long taskId, Long requesterId) {
        Task task = getTaskById(taskId, requesterId);

        if (!task.getReporter().getId().equals(requesterId) &&
                !task.getProject().getOwner().getId().equals(requesterId) &&
                userService.getUserById(requesterId).getRole() != User.Role.ADMIN) {
            throw BadRequestException.accessDenied("only reporter, project owner or ADMIN can delete task");
        }

        taskRepository.delete(task);
    }

    // ==================== ADMIN ====================

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    public List<Task> getTasksByPriority(Task.TaskPriority priority) {
        return taskRepository.findByPriority(priority);
    }

    public List<Task> getTasksCreatedAfter(LocalDateTime date) {
        return taskRepository.findByCreatedAtAfter(date);
    }
}