package com.lockin.api.focus.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lockin.api.focus.SessionType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SessionRequest(
        Long taskId,
        @NotNull SessionType type,
        @Min(1) @Max(180) int plannedMinutes,
        @Min(0) @Max(4 * 3600) int actualSeconds,
        boolean completed,
        @Min(0) @Max(1000) int distractions,
        @NotNull @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startedAt,
        @NotNull @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endedAt) {
}
