package com.taskflow.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// ==================== UpdateTaskRequest ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {

    @Size(min = 3, max = 200, message = "Task title must be between 3 and 200 characters")
    private String title;

    private String description;
    private String status;
    private String priority;
    private Long assigneeId;
}
