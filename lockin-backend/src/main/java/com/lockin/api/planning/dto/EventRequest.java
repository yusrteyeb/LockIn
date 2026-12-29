package com.lockin.api.planning.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lockin.api.planning.EventType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull EventType type,
        Long subjectId,
        @NotNull LocalDate date,
        @NotNull @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @NotNull @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        @Size(max = 100) String location,
        @Min(0) @Max(1440) int reminderMinutes) {
}
