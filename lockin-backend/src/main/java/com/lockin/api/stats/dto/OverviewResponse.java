package com.lockin.api.stats.dto;

import java.util.List;

/** Data for the Home screen: the weekly progress rings and today's focus. */
public record OverviewResponse(
        List<SubjectProgress> subjectsProgress,
        int todayFocusRounds,
        int todayFocusMinutes) {
}
