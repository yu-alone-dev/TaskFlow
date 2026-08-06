package com.taskflow.repository;

import com.taskflow.entity.Comment;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // ==================== Поиск по Задаче ====================
    List<Comment> findByTask(Task task);
    List<Comment> findByTaskId(Long taskId);

    // ==================== Поиск по Автору ====================
    List<Comment> findByAuthor(User author);
    List<Comment> findByAuthorId(Long authorId);

    // ==================== Поиск по Тексту ====================
    List<Comment> findByTextContainingIgnoreCase(String keyword);

    // ==================== Поиск по Датам ====================
    List<Comment> findByCreatedAtAfter(LocalDateTime date);
    List<Comment> findTop10ByOrderByCreatedAtDesc();
}