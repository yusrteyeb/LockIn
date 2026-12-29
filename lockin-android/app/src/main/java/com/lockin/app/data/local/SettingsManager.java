package com.lockin.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.lockin.app.data.model.SessionType;

/** Pomodoro settings chosen by the user, with the classic defaults (25 / 5 / 15, 4 rounds). */
public class SettingsManager {

    public static final int MIN_MINUTES = 1;
    public static final int MAX_FOCUS = 90;
    public static final int MAX_BREAK = 60;
    public static final int MIN_ROUNDS = 2;
    public static final int MAX_ROUNDS = 8;
    public static final int MAX_GOAL = 30;

    private static final String PREFS = "lockin_settings";
    private static final String KEY_FOCUS = "focus_minutes";
    private static final String KEY_SHORT = "short_break_minutes";
    private static final String KEY_LONG = "long_break_minutes";
    private static final String KEY_ROUNDS = "rounds_per_cycle";
    private static final String KEY_GOAL = "daily_goal";
    private static final String KEY_AUTO_START = "auto_start";

    private final SharedPreferences prefs;

    public SettingsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getFocusMinutes() { return prefs.getInt(KEY_FOCUS, 25); }
    public int getShortBreakMinutes() { return prefs.getInt(KEY_SHORT, 5); }
    public int getLongBreakMinutes() { return prefs.getInt(KEY_LONG, 15); }
    public int getRoundsPerCycle() { return prefs.getInt(KEY_ROUNDS, 4); }
    public int getDailyGoal() { return prefs.getInt(KEY_GOAL, 8); }
    public boolean isAutoStart() { return prefs.getBoolean(KEY_AUTO_START, false); }

    public int getMinutes(SessionType phase) {
        switch (phase) {
            case SHORT_BREAK: return getShortBreakMinutes();
            case LONG_BREAK: return getLongBreakMinutes();
            default: return getFocusMinutes();
        }
    }

    public void saveTimer(int focus, int shortBreak, int longBreak, int rounds, int dailyGoal) {
        prefs.edit()
                .putInt(KEY_FOCUS, focus)
                .putInt(KEY_SHORT, shortBreak)
                .putInt(KEY_LONG, longBreak)
                .putInt(KEY_ROUNDS, rounds)
                .putInt(KEY_GOAL, dailyGoal)
                .apply();
    }

    public void setAutoStart(boolean autoStart) {
        prefs.edit().putBoolean(KEY_AUTO_START, autoStart).apply();
    }
}
