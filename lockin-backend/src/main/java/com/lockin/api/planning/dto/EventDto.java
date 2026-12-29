package com.lockin.api.planning.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lockin.api.planning.EventType;
import com.lockin.api.planning.PlanningEvent;
import com.lockin.api.subject.Subject;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventDto(
        Long id,
        String title,
        EventType type,
        Long subjectId,
        String subjectName,
        String subjectColor,
        LocalDate date,
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        String location,
        int reminderMinutes) {

    public static EventDto from(PlanningEvent event) {
        Subject subject = event.getSubject();
        return new EventDto(
                event.getId(),
                event.getTitle(),
                event.getType(),
                subject != null ? subject.getId() : null,
                subject != null ? subject.getName() : null,
                subject != null ? subject.getColorHex() : null,
                event.getDate(),
                event.getStartTime(),
                event.getEndTime(),
                event.getLocation(),
                event.getReminderMinutes());
    }
}
