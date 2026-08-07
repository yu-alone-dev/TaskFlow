package com.taskflow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class CommentResponse {

    private Long id;
    private String text;

    private Long taskId;
    private String taskTitle;

    private Long authorId;
    private String authorUsername;

    private LocalDateTime createdAt;
}
