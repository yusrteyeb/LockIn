package com.lockin.app.ui.focus;

import static org.junit.Assert.assertEquals;

import com.lockin.app.data.local.TimerState;
import com.lockin.app.data.model.SessionType;

import org.junit.Test;

public class PomodoroEngineTest {

    private final PomodoroEngine engine = new PomodoroEngine(4);

    @Test
    public void fullCycle_focusAndShortBreaks_thenLongBreak() {
        TimerState state = new TimerState();
        SessionType[] expected = {
                SessionType.SHORT_BREAK, SessionType.FOCUS,
                SessionType.SHORT_BREAK, SessionType.FOCUS,
                SessionType.SHORT_BREAK, SessionType.FOCUS,
                SessionType.LONG_BREAK, SessionType.FOCUS};

        for (SessionType next : expected) {
            state.phase = engine.nextPhase(state);
            assertEquals(next, state.phase);
        }
        assertEquals("cycle restarts after the long break", 0, state.roundsInCycle);
    }

    @Test
    public void shortBreak_doesNotCountAsRound() {
        TimerState state = new TimerState();
        state.phase = SessionType.SHORT_BREAK;
        state.roundsInCycle = 2;

        assertEquals(SessionType.FOCUS, engine.nextPhase(state));
        assertEquals(2, state.roundsInCycle);
    }

    @Test
    public void remainingTime_whenPausedOrRunning() {
        TimerState state = new TimerState();
        state.plannedMinutes = 25;
        assertEquals("idle shows the full duration", 25 * 60_000L, state.remainingAt(0));

        state.active = true;
        state.running = true;
        state.endAtMillis = 10_000;
        assertEquals(4_000, state.remainingAt(6_000));
        assertEquals("never negative", 0, state.remainingAt(20_000));

        state.running = false;
        state.remainingMillis = 90_000;
        assertEquals(90_000, state.remainingAt(999_999));
        assertEquals(25 * 60 - 90, state.elapsedSecondsAt(0));
    }
}
