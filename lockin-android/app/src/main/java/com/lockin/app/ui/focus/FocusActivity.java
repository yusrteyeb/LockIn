package com.lockin.app.ui.focus;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.PowerManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.lockin.app.R;
import com.lockin.app.data.local.SettingsManager;
import com.lockin.app.data.local.TimerState;
import com.lockin.app.data.local.TimerStateStore;
import com.lockin.app.data.model.SessionRequest;
import com.lockin.app.data.model.SessionType;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.notification.NotificationHelper;
import com.lockin.app.notification.ReminderScheduler;
import com.lockin.app.ui.base.BaseNavActivity;
import com.lockin.app.ui.widget.RingProgressView;
import com.lockin.app.ui.widget.SegmentedControl;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Labels;

import java.util.ArrayList;
import java.util.List;

/**
 * Focus tab: the Pomodoro timer.
 * <p>
 * The timer state lives in {@link TimerStateStore}, not in this activity, and the lifecycle
 * callbacks only connect the screen to it:
 * <ul>
 *   <li>{@code onResume}: reload the state; a phase that ended while we were away is completed now.</li>
 *   <li>{@code onPause}: stop the on-screen countdown (the end alarm keeps running).</li>
 *   <li>{@code onStop}: if the user leaves the app during a running phase, count a distraction
 *       and post a "come back" notification.</li>
 * </ul>
 */
public class FocusActivity extends BaseNavActivity {

    private static final SessionType[] PHASES = {SessionType.FOCUS, SessionType.SHORT_BREAK, SessionType.LONG_BREAK};
    private static final long TICK_MILLIS = 250;

    private SegmentedControl segmentPhase;
    private RingProgressView ring;
    private TextView tvTimer;
    private TextView tvPhase;
    private TextView tvRounds;
    private Spinner spinnerTask;
    private Button btnStart;
    private Button btnQuit;

    private TimerStateStore store;
    private SettingsManager settings;
    private TimerState state;
    private CountDownTimer countdown;
    private final List<Task> openTasks = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);
        setupBottomNav();

        store = new TimerStateStore(this);
        settings = new SettingsManager(this);
        state = store.load();

        segmentPhase = findViewById(R.id.segment_phase);
        ring = findViewById(R.id.ring);
        tvTimer = findViewById(R.id.tv_timer);
        tvPhase = findViewById(R.id.tv_phase);
        tvRounds = findViewById(R.id.tv_rounds);
        spinnerTask = findViewById(R.id.spinner_task);
        btnStart = findViewById(R.id.btn_start);
        btnQuit = findViewById(R.id.btn_quit);

        segmentPhase.setOptions(getString(R.string.phase_focus), getString(R.string.phase_short_break),
                getString(R.string.phase_long_break));
        segmentPhase.setOnSegmentSelectedListener(index -> {
            if (!state.active) {
                state.phase = PHASES[index];
                store.save(state);
                render();
            }
        });

        MaterialSwitch switchAutoStart = findViewById(R.id.switch_auto_start);
        switchAutoStart.setChecked(settings.isAutoStart());
        switchAutoStart.setOnCheckedChangeListener((button, checked) -> settings.setAutoStart(checked));

        btnStart.setOnClickListener(v -> onStartPauseClick());
        btnQuit.setOnClickListener(v -> confirmQuit());
        findViewById(R.id.btn_settings).setOnClickListener(v ->
                SettingsDialog.show(this, settings, this::render));

        loadTasks();
    }

    @Override
    protected int currentTabId() {
        return R.id.nav_focus;
    }

    // ---------------------------------------------------------------- lifecycle

    @Override
    protected void onResume() {
        super.onResume();
        state = store.load();
        NotificationHelper.cancel(this, NotificationHelper.ID_DISTRACTION);
        if (state.active && state.running && state.remainingAt(now()) == 0) {
            completePhase();   // it ended while the screen was not visible
        } else {
            render();
            if (state.active && state.running) {
                startCountdown();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopCountdown();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (userLeftDuringFocus()) {
            state.distractions++;
            store.save(state);
            NotificationHelper.show(this, NotificationHelper.ID_DISTRACTION, NotificationHelper.CHANNEL_FOCUS,
                    getString(R.string.notif_distraction_title), getString(R.string.notif_distraction_text),
                    FocusActivity.class);
        }
    }

    /**
     * A distraction = leaving the app while a focus phase is counting down.
     * Not a distraction: rotating the screen, switching to another LockIn tab, or locking the phone.
     */
    private boolean userLeftDuringFocus() {
        boolean screenOn = getSystemService(PowerManager.class).isInteractive();
        return state.active && state.running && state.phase == SessionType.FOCUS
                && !isChangingConfigurations() && !isFinishing() && !openingAnotherTab && screenOn;
    }

    // ---------------------------------------------------------------- actions

    private void onStartPauseClick() {
        if (!state.active) {
            start();
        } else if (state.running) {
            pause();
        } else {
            resume();
        }
    }

    private void start() {
        long now = now();
        state.active = true;
        state.running = true;
        state.plannedMinutes = settings.getMinutes(state.phase);
        state.startedAtMillis = now;
        state.endAtMillis = now + state.plannedMinutes * 60_000L;
        state.taskId = selectedTaskId();
        state.distractions = 0;
        store.save(state);
        ReminderScheduler.scheduleFocusEnd(this, state.endAtMillis, state.phase);
        render();
        startCountdown();
    }

    private void pause() {
        state.remainingMillis = state.remainingAt(now());
        state.running = false;
        store.save(state);
        ReminderScheduler.cancelFocusEnd(this);
        stopCountdown();
        render();
    }

    private void resume() {
        state.endAtMillis = now() + state.remainingMillis;
        state.running = true;
        store.save(state);
        ReminderScheduler.scheduleFocusEnd(this, state.endAtMillis, state.phase);
        render();
        startCountdown();
    }

    /** The countdown reached zero: save the session and move to the next phase. */
    private void completePhase() {
        stopCountdown();
        ReminderScheduler.cancelFocusEnd(this);
        NotificationHelper.cancel(this, NotificationHelper.ID_FOCUS_END);

        recordSession(true, state.plannedMinutes * 60, state.endAtMillis);
        Toast.makeText(this, state.phase == SessionType.FOCUS
                ? R.string.focus_done_focus : R.string.focus_done_break, Toast.LENGTH_LONG).show();

        SessionType next = new PomodoroEngine(settings.getRoundsPerCycle()).nextPhase(state);
        long taskId = state.taskId;
        state.reset();
        state.phase = next;
        store.save(state);

        if (settings.isAutoStart()) {
            selectTask(taskId);
            start();
        } else {
            render();
        }
    }

    private void confirmQuit() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.focus_quit_title)
                .setMessage(R.string.focus_quit_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_quit, (d, w) -> quit())
                .show();
    }

    /** Abandons the current phase: it is saved as not completed with the time really spent. */
    private void quit() {
        stopCountdown();
        ReminderScheduler.cancelFocusEnd(this);
        int elapsed = state.elapsedSecondsAt(now());
        if (elapsed > 0) {
            recordSession(false, elapsed, now());
        }
        state.reset();
        store.save(state);
        render();
    }

    private void recordSession(boolean completed, int actualSeconds, long endedAtMillis) {
        Long taskId = state.phase == SessionType.FOCUS && state.taskId != TimerState.NO_TASK ? state.taskId : null;
        SessionRequest request = new SessionRequest(taskId, state.phase, state.plannedMinutes, actualSeconds,
                completed, state.distractions, DateUtils.toApiDateTime(state.startedAtMillis),
                DateUtils.toApiDateTime(endedAtMillis));
        api.recordSession(request).enqueue(new ApiCallback<Void>(this) {
            @Override
            public void onSuccess(Void body) {
                loadTasks(); // pomodoro counts of the tasks changed
            }
        });
    }

    // ---------------------------------------------------------------- countdown & display

    private void startCountdown() {
        stopCountdown();
        countdown = new CountDownTimer(state.remainingAt(now()), TICK_MILLIS) {
            @Override
            public void onTick(long millisUntilFinished) {
                renderTime();
            }

            @Override
            public void onFinish() {
                completePhase();
            }
        }.start();
    }

    private void stopCountdown() {
        if (countdown != null) {
            countdown.cancel();
            countdown = null;
        }
    }

    private void render() {
        if (!state.active) {
            state.plannedMinutes = settings.getMinutes(state.phase);
        }
        segmentPhase.setSelectedIndex(state.phase.ordinal());
        segmentPhase.setEnabled(!state.active);
        tvPhase.setText(Labels.phase(this, state.phase));
        tvRounds.setText(getString(R.string.value_fraction, state.roundsInCycle, settings.getRoundsPerCycle()));
        spinnerTask.setEnabled(!state.active);
        btnQuit.setEnabled(state.active);
        btnQuit.setAlpha(state.active ? 1f : 0.4f);
        if (!state.active) {
            btnStart.setText(R.string.btn_start);
        } else {
            btnStart.setText(state.running ? R.string.btn_pause : R.string.btn_resume);
        }
        renderTime();
    }

    private void renderTime() {
        long remaining = state.remainingAt(now());
        long total = Math.max(1, state.plannedMinutes * 60_000L);
        tvTimer.setText(DateUtils.formatTimer(remaining));
        ring.setProgress((float) remaining / total);
    }

    // ---------------------------------------------------------------- task picker

    private void loadTasks() {
        api.getTasks(null, null).enqueue(new ApiCallback<List<Task>>(this) {
            @Override
            public void onSuccess(List<Task> tasks) {
                long keep = state.active ? state.taskId : selectedTaskId();
                openTasks.clear();
                List<String> names = new ArrayList<>();
                names.add(getString(R.string.focus_no_task));
                for (Task task : tasks) {
                    if (!task.isDone()) {
                        openTasks.add(task);
                        names.add(task.getTitle());
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(FocusActivity.this, R.layout.item_spinner, names);
                adapter.setDropDownViewResource(R.layout.item_spinner);
                spinnerTask.setAdapter(adapter);
                selectTask(keep);
            }
        });
    }

    private long selectedTaskId() {
        int position = spinnerTask.getSelectedItemPosition();
        return position <= 0 || position > openTasks.size() ? TimerState.NO_TASK : openTasks.get(position - 1).getId();
    }

    private void selectTask(long taskId) {
        for (int i = 0; i < openTasks.size(); i++) {
            if (openTasks.get(i).getId() == taskId) {
                spinnerTask.setSelection(i + 1);
                return;
            }
        }
        spinnerTask.setSelection(0);
    }

    private static long now() {
        return System.currentTimeMillis();
    }
}
