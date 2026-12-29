package com.lockin.api.stats.dto;

/** Weekly progress of one subject: tasks done this week / (open tasks + tasks done this week). */
public record SubjectProgress(
        Long subjectId,
        String name,
        String colorHex,
        int doneTasks,
        int totalTasks,
        int percent) {
}
