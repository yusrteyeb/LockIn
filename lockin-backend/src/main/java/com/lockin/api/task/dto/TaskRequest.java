package com.lockin.api.task.dto;

import com.lockin.api.task.Priority;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Body for creating or updating a task. The status changes through PATCH /status. */
public record TaskRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 500) String description,
        Long subjectId,
        @NotNull Priority priority,
        LocalDate dueDate,
        @Min(1) @Max(20) int estimatedPomodoros) {
}
