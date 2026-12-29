package com.lockin.app.ui.focus;

import com.lockin.app.data.local.TimerState;
import com.lockin.app.data.model.SessionType;

/**
 * Pomodoro rules, without any Android code (so it can be unit-tested):
 * focus → short break, and after N focus rounds → long break, then a new cycle.
 */
public class PomodoroEngine {

    private final int roundsPerCycle;

    public PomodoroEngine(int roundsPerCycle) {
        this.roundsPerCycle = roundsPerCycle;
    }

    /** Updates the cycle counter of {@code state} and returns the phase that comes next. */
    public SessionType nextPhase(TimerState state) {
        switch (state.phase) {
            case FOCUS:
                state.roundsInCycle++;
                return state.roundsInCycle >= roundsPerCycle ? SessionType.LONG_BREAK : SessionType.SHORT_BREAK;
            case LONG_BREAK:
                state.roundsInCycle = 0;
                return SessionType.FOCUS;
            default:
                return SessionType.FOCUS;
        }
    }
}
