package com.lockin.app.data.local;

import com.lockin.app.data.model.SessionType;

/**
 * State of the Pomodoro timer. It is saved in SharedPreferences so the timer
 * survives rotation, the app going to the background and even the process being killed.
 */
public class TimerState {

    public static final long NO_TASK = -1;

    /** Phase selected or running. */
    public SessionType phase = SessionType.FOCUS;
    /** Focus rounds finished in the current cycle (reset after a long break). */
    public int roundsInCycle;

    /** True while a phase has been started and not yet finished or quit. */
    public boolean active;
    /** True when counting down, false when paused. Only meaningful if active. */
    public boolean running;
    public int plannedMinutes;
    public long startedAtMillis;
    /** Wall-clock time the phase ends, when running. */
    public long endAtMillis;
    /** Time left, when paused. */
    public long remainingMillis;
    public long taskId = NO_TASK;
    public int distractions;

    public long remainingAt(long nowMillis) {
        if (!active) {
            return plannedMinutes * 60_000L;
        }
        return running ? Math.max(0, endAtMillis - nowMillis) : remainingMillis;
    }

    /** Seconds really spent counting down, for an abandoned phase. */
    public int elapsedSecondsAt(long nowMillis) {
        long total = plannedMinutes * 60_000L;
        return (int) ((total - remainingAt(nowMillis)) / 1000);
    }

    /** Ends the current phase but keeps the cycle progress. */
    public void reset() {
        active = false;
        running = false;
        startedAtMillis = 0;
        endAtMillis = 0;
        remainingMillis = 0;
        taskId = NO_TASK;
        distractions = 0;
    }
}
