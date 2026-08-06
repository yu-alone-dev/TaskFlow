package com.taskflow.repository;

import com.taskflow.entity.Project;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // ==================== Поиск по Названию ====================
    List<Task> findByTitleContainingIgnoreCase(String keyword);

    // ==================== Поиск по Описанию ====================
    List<Task> findByDescriptionContainingIgnoreCase(String keyword);

    // ==================== Поиск по Статусу и Приоритетам ====================
    List<Task> findByStatus(Task.TaskStatus status);
    List<Task> findByPriority(Task.TaskPriority priority);

    // ==================== Поиск по Срокам ====================
    List<Task> findByDueDateAfter(LocalDateTime date);
    List<Task> findTop10ByOrderByDueDateDesc();

    // ==================== Поиск по Проектам ====================
    List<Task> findByProject(Project project);
    List<Task> findByProjectId(Long projectId);

    // ==================== Поиск по Исполнителям ====================
    List<Task> findByAssignee(User assignee);
    List<Task> findByAssigneeId(Long assigneeId);

    // ==================== Поиск по Заказчикам ====================
    List<Task> findByReporter(User reporter);
    List<Task> findByReporterId(Long reporterId);

    // ==================== Поиск по Комбинациям ====================
    List<Task> findByProjectAndStatus(Project project, Task.TaskStatus status);
    List<Task> findByAssigneeAndStatus(User assignee, Task.TaskStatus status);
    List<Task> findByProjectAndPriority(Project project, Task.TaskPriority priority);

    // ==================== Поиск по Датам ====================
    List<Task> findByCreatedAtAfter(LocalDateTime date);
    List<Task> findTop10ByOrderByCreatedAtDesc();

    List<Task> findByUpdatedAtAfter(LocalDateTime date);
    List<Task> findTop10ByOrderByUpdatedAtDesc();
}
