package com.lockin.api.task.dto;

import com.lockin.api.task.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull TaskStatus status) {
}
