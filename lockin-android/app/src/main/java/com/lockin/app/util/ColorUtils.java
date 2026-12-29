package com.lockin.app.util;

import android.graphics.Color;

import java.util.Locale;

public final class ColorUtils {

    private ColorUtils() {
    }

    /** "#4F7CF7" → color int, or the fallback when missing or invalid. */
    public static int parse(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    /** color int → "#4F7CF7" */
    public static String toHex(int color) {
        return String.format(Locale.US, "#%06X", 0xFFFFFF & color);
    }
}
