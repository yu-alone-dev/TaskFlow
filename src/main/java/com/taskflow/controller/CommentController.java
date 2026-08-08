package com.taskflow.controller;

import com.taskflow.dto.request.AddCommentRequest;
import com.taskflow.dto.response.CommentResponse;
import com.taskflow.entity.Comment;
import com.taskflow.mapper.CommentMapper;
import com.taskflow.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    @PostMapping
    public ResponseEntity<CommentResponse> addComment(@Valid @RequestBody AddCommentRequest request,
                                                      @AuthenticationPrincipal Long authorId) {
        Comment comment = commentService.addComment(request.getTaskId(), request.getText(), authorId);
        return ResponseEntity.ok(commentMapper.toResponse(comment));
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByTask(@PathVariable Long taskId,
                                                                   @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(
                commentService.getCommentsByTask(taskId, userId).stream().map(commentMapper::toResponse).toList()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}