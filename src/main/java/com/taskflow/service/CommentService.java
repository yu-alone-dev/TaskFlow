package com.taskflow.service;

import com.taskflow.entity.Comment;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final UserService userService;

    // ==================== Доступно всем авторизованным ====================

    public Comment addComment(Long taskId, String text, Long authorId) {
        if (text == null || text.isBlank()) {
            throw BadRequestException.empty("Comment text");
        }

        Task task = taskService.getTaskById(taskId, authorId);
        User author = userService.getUserById(authorId);

        Comment comment = Comment.builder()
                .text(text)
                .task(task)
                .author(author)
                .build();

        return commentRepository.save(comment);
    }

    public List<Comment> getCommentsByTask(Long taskId, Long userId) {
        taskService.getTaskById(taskId, userId);
        return commentRepository.findByTaskId(taskId);
    }

    // ==================== ADMIN ====================

    public void deleteComment(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw ResourceNotFoundException.byId("Comment", commentId);
        }
        commentRepository.deleteById(commentId);
    }

    public List<Comment> getCommentsCreatedAfter(LocalDateTime date) {
        return commentRepository.findByCreatedAtAfter(date);
    }
}