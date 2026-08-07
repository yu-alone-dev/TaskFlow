package com.taskflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {

    @NotBlank(message = "Task title must not be empty")
    @Size(min = 3, max = 200, message = "Task title must be between 3 and 200 characters")
    private String title;

    private String description;

    @NotNull(message = "Project ID must not be null")
    private Long projectId;

    private Long assigneeId;
}