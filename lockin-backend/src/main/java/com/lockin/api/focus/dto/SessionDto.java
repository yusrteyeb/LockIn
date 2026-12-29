package com.lockin.api.focus.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lockin.api.focus.FocusSession;
import com.lockin.api.focus.SessionType;
import com.lockin.api.task.Task;

import java.time.LocalDateTime;

public record SessionDto(
        Long id,
        Long taskId,
        String taskTitle,
        SessionType type,
        int plannedMinutes,
        int actualSeconds,
        boolean completed,
        int distractions,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startedAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endedAt) {

    public static SessionDto from(FocusSession session) {
        Task task = session.getTask();
        return new SessionDto(
                session.getId(),
                task != null ? task.getId() : null,
                task != null ? task.getTitle() : null,
                session.getType(),
                session.getPlannedMinutes(),
                session.getActualSeconds(),
                session.isCompleted(),
                session.getDistractions(),
                session.getStartedAt(),
                session.getEndedAt());
    }
}
