// TaskRequest.java
package com.deepak.taskManager.dto;

import com.deepak.taskManager.entity.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Title is required") @Size(max = 200) String title,
        @Size(max = 1000) String description,
        TaskStatus status,
        @FutureOrPresent(message = "Due date cannot be in the past") LocalDate dueDate,
        Long assigneeId) { }