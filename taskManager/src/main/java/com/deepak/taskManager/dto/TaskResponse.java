// TaskResponse.java
package com.deepak.taskManager.dto;

import com.deepak.taskManager.entity.Task;
import com.deepak.taskManager.entity.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(Long id, String title, String description, TaskStatus status,
                           LocalDate dueDate, Long projectId, String assigneeName, Instant createdAt) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getDueDate(), t.getProject().getId(),
                t.getAssignee() != null ? t.getAssignee().getName() : null,
                t.getCreatedAt());
    }
}