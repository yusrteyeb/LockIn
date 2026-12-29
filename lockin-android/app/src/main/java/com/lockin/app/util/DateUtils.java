package com.lockin.app.util;

import android.content.Context;

import com.lockin.app.R;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Date helpers: API formats (fixed) and display formats (follow the phone language). */
public final class DateUtils {

    private static final DateTimeFormatter API_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter API_TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.US);
    private static final DateTimeFormatter API_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    private DateUtils() {
    }

    // ---- API formats ----

    public static String toApi(LocalDate date) {
        return date == null ? null : API_DATE.format(date);
    }

    public static String toApi(LocalTime time) {
        return API_TIME.format(time);
    }

    public static String toApiDateTime(long epochMillis) {
        return API_DATE_TIME.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault()));
    }

    public static LocalDate parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value, API_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime parseTime(String value) {
        return LocalTime.parse(value, API_TIME);
    }

    public static long toMillis(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    // ---- Display formats ----

    /** "lundi 8 décembre" */
    public static String formatDayLong(LocalDate date) {
        return DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()).format(date);
    }

    /** "8 déc. 2026" */
    public static String formatDate(LocalDate date) {
        return DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()).format(date);
    }

    /** "décembre 2026" */
    public static String formatMonth(LocalDate date) {
        return DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()).format(date);
    }

    public static String formatTime(LocalTime time) {
        return DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).format(time);
    }

    /** Countdown text, like the mock-up: "24 : 58" */
    public static String formatTimer(long millis) {
        long totalSeconds = (millis + 999) / 1000;
        return String.format(Locale.getDefault(), "%02d : %02d", totalSeconds / 60, totalSeconds % 60);
    }

    /** "8h 0m", or "45 min" under one hour. */
    public static String formatDuration(Context context, int minutes) {
        if (minutes < 60) {
            return context.getString(R.string.duration_minutes, minutes);
        }
        return context.getString(R.string.duration_hours_minutes, minutes / 60, minutes % 60);
    }
}
