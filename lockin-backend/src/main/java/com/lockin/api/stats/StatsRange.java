package com.lockin.api.stats;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * The period covered by the statistics and how it is cut into chart bars.
 * Bar labels are language-neutral codes ("MON", "W1", "08h"); the app translates them.
 */
public enum StatsRange {

    /** Today, 6 bars of 4 hours. */
    DAY {
        @Override public LocalDate start(LocalDate today) { return today; }
        @Override public LocalDate end(LocalDate today) { return today; }
        @Override public List<String> labels(LocalDate today) {
            List<String> labels = new ArrayList<>();
            for (int hour = 0; hour < 24; hour += 4) {
                labels.add(String.format("%02dh", hour));
            }
            return labels;
        }
        @Override public int bucketOf(LocalDateTime time, LocalDate today) { return time.getHour() / 4; }
    },

    /** Current week Monday→Sunday, one bar per day. */
    WEEK {
        @Override public LocalDate start(LocalDate today) {
            return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
        @Override public LocalDate end(LocalDate today) { return start(today).plusDays(6); }
        @Override public List<String> labels(LocalDate today) {
            List<String> labels = new ArrayList<>();
            for (DayOfWeek day : DayOfWeek.values()) {
                labels.add(day.name().substring(0, 3));
            }
            return labels;
        }
        @Override public int bucketOf(LocalDateTime time, LocalDate today) {
            return time.getDayOfWeek().getValue() - 1;
        }
    },

    /** Current calendar month, one bar per block of 7 days (W1…W5). */
    MONTH {
        @Override public LocalDate start(LocalDate today) { return today.withDayOfMonth(1); }
        @Override public LocalDate end(LocalDate today) {
            return today.with(TemporalAdjusters.lastDayOfMonth());
        }
        @Override public List<String> labels(LocalDate today) {
            int weeks = (today.lengthOfMonth() + 6) / 7;
            List<String> labels = new ArrayList<>();
            for (int w = 1; w <= weeks; w++) {
                labels.add("W" + w);
            }
            return labels;
        }
        @Override public int bucketOf(LocalDateTime time, LocalDate today) {
            return (time.getDayOfMonth() - 1) / 7;
        }
    };

    /** First day of the range (inclusive). */
    public abstract LocalDate start(LocalDate today);

    /** Last day of the range (inclusive). */
    public abstract LocalDate end(LocalDate today);

    public abstract List<String> labels(LocalDate today);

    public abstract int bucketOf(LocalDateTime time, LocalDate today);
}
