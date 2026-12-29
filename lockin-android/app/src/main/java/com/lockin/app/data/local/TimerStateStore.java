package com.lockin.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.lockin.app.data.model.SessionType;

/** Saves and restores the {@link TimerState}. */
public class TimerStateStore {

    private static final String PREFS = "lockin_timer";

    private final SharedPreferences prefs;

    public TimerStateStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public TimerState load() {
        TimerState s = new TimerState();
        s.phase = SessionType.valueOf(prefs.getString("phase", SessionType.FOCUS.name()));
        s.roundsInCycle = prefs.getInt("rounds_in_cycle", 0);
        s.active = prefs.getBoolean("active", false);
        s.running = prefs.getBoolean("running", false);
        s.plannedMinutes = prefs.getInt("planned_minutes", 0);
        s.startedAtMillis = prefs.getLong("started_at", 0);
        s.endAtMillis = prefs.getLong("end_at", 0);
        s.remainingMillis = prefs.getLong("remaining", 0);
        s.taskId = prefs.getLong("task_id", TimerState.NO_TASK);
        s.distractions = prefs.getInt("distractions", 0);
        return s;
    }

    public void save(TimerState s) {
        prefs.edit()
                .putString("phase", s.phase.name())
                .putInt("rounds_in_cycle", s.roundsInCycle)
                .putBoolean("active", s.active)
                .putBoolean("running", s.running)
                .putInt("planned_minutes", s.plannedMinutes)
                .putLong("started_at", s.startedAtMillis)
                .putLong("end_at", s.endAtMillis)
                .putLong("remaining", s.remainingMillis)
                .putLong("task_id", s.taskId)
                .putInt("distractions", s.distractions)
                .apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
