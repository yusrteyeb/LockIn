package com.lockin.api.task.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lockin.api.subject.Subject;
import com.lockin.api.task.Priority;
import com.lockin.api.task.Task;
import com.lockin.api.task.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskDto(
        Long id,
        String title,
        String description,
        Long subjectId,
        String subjectName,
        String subjectColor,
        Priority priority,
        TaskStatus status,
        LocalDate dueDate,
        int estimatedPomodoros,
        int completedPomodoros,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime completedAt) {

    public static TaskDto from(Task task) {
        Subject subject = task.getSubject();
        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                subject != null ? subject.getId() : null,
                subject != null ? subject.getName() : null,
                subject != null ? subject.getColorHex() : null,
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getEstimatedPomodoros(),
                task.getCompletedPomodoros(),
                task.getCreatedAt(),
                task.getCompletedAt());
    }
}
