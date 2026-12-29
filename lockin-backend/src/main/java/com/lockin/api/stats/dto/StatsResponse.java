package com.lockin.api.stats.dto;

import com.lockin.api.stats.StatsRange;

import java.time.LocalDate;
import java.util.List;

/**
 * Statistics for a range. {@code days} lets the app compute the rounds goal
 * (daily goal × days) shown as "16/20".
 */
public record StatsResponse(
        StatsRange range,
        LocalDate from,
        LocalDate to,
        int days,
        int focusRounds,
        int focusMinutes,
        int tasksCompleted,
        int distractions,
        List<BreakdownItem> breakdown) {
}
