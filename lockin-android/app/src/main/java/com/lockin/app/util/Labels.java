package com.lockin.app.util;

import android.content.Context;

import com.lockin.app.R;
import com.lockin.app.data.model.EventType;
import com.lockin.app.data.model.Priority;
import com.lockin.app.data.model.SessionType;

/** Translated labels and colours for the backend enums and codes. */
public final class Labels {

    private static final String[] DAY_CODES = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};

    private Labels() {
    }

    public static String eventType(Context context, EventType type) {
        switch (type) {
            case EXAM: return context.getString(R.string.type_exam);
            case REVISION: return context.getString(R.string.type_revision);
            default: return context.getString(R.string.type_course);
        }
    }

    public static int eventTypeColor(Context context, EventType type) {
        switch (type) {
            case EXAM: return context.getColor(R.color.type_exam);
            case REVISION: return context.getColor(R.color.type_revision);
            default: return context.getColor(R.color.type_course);
        }
    }

    public static String priority(Context context, Priority priority) {
        switch (priority) {
            case HIGH: return context.getString(R.string.priority_high);
            case LOW: return context.getString(R.string.priority_low);
            default: return context.getString(R.string.priority_medium);
        }
    }

    public static int priorityColor(Context context, Priority priority) {
        switch (priority) {
            case HIGH: return context.getColor(R.color.priority_high);
            case LOW: return context.getColor(R.color.priority_low);
            default: return context.getColor(R.color.priority_medium);
        }
    }

    public static String phase(Context context, SessionType phase) {
        switch (phase) {
            case SHORT_BREAK: return context.getString(R.string.phase_short_break);
            case LONG_BREAK: return context.getString(R.string.phase_long_break);
            default: return context.getString(R.string.phase_focus);
        }
    }

    /** Chart label codes from the backend: "MON" → "Lun", "W2" → "S2", "08h" stays "08h". */
    public static String chartLabel(Context context, String code) {
        for (int i = 0; i < DAY_CODES.length; i++) {
            if (DAY_CODES[i].equals(code)) {
                return context.getResources().getStringArray(R.array.days_short)[i];
            }
        }
        if (code.startsWith("W")) {
            try {
                return context.getString(R.string.week_label, Integer.parseInt(code.substring(1)));
            } catch (NumberFormatException ignored) {
                return code;
            }
        }
        return code;
    }
}
