package com.lockin.app.ui.planning;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.lockin.app.R;
import com.lockin.app.data.model.EventRequest;
import com.lockin.app.data.model.EventType;
import com.lockin.app.data.model.PlanningEvent;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.notification.ReminderScheduler;
import com.lockin.app.ui.base.BaseActivity;
import com.lockin.app.ui.subjects.SubjectSpinner;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Validators;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Create an event on {@link #EXTRA_DATE}, or edit / delete the event passed (as JSON)
 * in {@link #EXTRA_EVENT}.
 */
public class EventFormActivity extends BaseActivity {

    public static final String EXTRA_EVENT = "event_json";
    public static final String EXTRA_DATE = "date";

    private static final LocalTime DEFAULT_START = LocalTime.of(8, 0);
    private static final LocalTime DEFAULT_END = LocalTime.of(10, 0);
    private static final String STATE_DATE = "date";
    private static final String STATE_START = "start";
    private static final String STATE_END = "end";
    private static final String STATE_SUBJECT = "subject_id";

    private EditText etTitle;
    private EditText etLocation;
    private RadioGroup rgType;
    private TextView tvDate;
    private TextView tvStart;
    private TextView tvEnd;
    private Spinner spinnerReminder;
    private Button btnSave;
    private SubjectSpinner subjectSpinner;
    private int[] reminderValues;

    private PlanningEvent existing;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_form);

        String json = getIntent().getStringExtra(EXTRA_EVENT);
        existing = json == null ? null : new Gson().fromJson(json, PlanningEvent.class);
        setupTopBar(existing == null ? R.string.event_new : R.string.event_edit);

        etTitle = findViewById(R.id.et_title);
        etLocation = findViewById(R.id.et_location);
        rgType = findViewById(R.id.rg_type);
        tvDate = findViewById(R.id.tv_date);
        tvStart = findViewById(R.id.tv_start);
        tvEnd = findViewById(R.id.tv_end);
        btnSave = findViewById(R.id.btn_save);
        subjectSpinner = new SubjectSpinner((Spinner) findViewById(R.id.spinner_subject));

        spinnerReminder = findViewById(R.id.spinner_reminder);
        ArrayAdapter<CharSequence> reminderAdapter =
                ArrayAdapter.createFromResource(this, R.array.reminder_options, R.layout.item_spinner);
        reminderAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerReminder.setAdapter(reminderAdapter);
        reminderValues = getResources().getIntArray(R.array.reminder_values);

        tvDate.setOnClickListener(v -> pickDate());
        tvStart.setOnClickListener(v -> pickTime(true));
        tvEnd.setOnClickListener(v -> pickTime(false));
        btnSave.setOnClickListener(v -> save());
        Button btnDelete = findViewById(R.id.btn_delete);
        btnDelete.setVisibility(existing != null ? View.VISIBLE : View.GONE);
        btnDelete.setOnClickListener(v -> confirmDelete());

        Long subjectId;
        if (savedInstanceState != null) {
            // Rotation: text fields, radios and the reminder spinner restore themselves.
            date = DateUtils.parseDate(savedInstanceState.getString(STATE_DATE));
            start = DateUtils.parseTime(savedInstanceState.getString(STATE_START));
            end = DateUtils.parseTime(savedInstanceState.getString(STATE_END));
            long saved = savedInstanceState.getLong(STATE_SUBJECT, 0);
            subjectId = saved > 0 ? saved : null;
        } else if (existing != null) {
            fillFrom(existing);
            subjectId = existing.getSubjectId();
        } else {
            LocalDate requested = DateUtils.parseDate(getIntent().getStringExtra(EXTRA_DATE));
            date = requested != null ? requested : LocalDate.now();
            start = DEFAULT_START;
            end = DEFAULT_END;
            subjectId = null;
        }
        subjectSpinner.load(this, api, subjectId);
        showDateTime();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE, DateUtils.toApi(date));
        outState.putString(STATE_START, DateUtils.toApi(start));
        outState.putString(STATE_END, DateUtils.toApi(end));
        Long subjectId = subjectSpinner.getSelectedId();
        outState.putLong(STATE_SUBJECT, subjectId == null ? 0 : subjectId);
    }

    private void fillFrom(PlanningEvent event) {
        etTitle.setText(event.getTitle());
        etLocation.setText(event.getLocation());
        rgType.check(radioFor(event.getType()));
        date = DateUtils.parseDate(event.getDate());
        start = DateUtils.parseTime(event.getStartTime());
        end = DateUtils.parseTime(event.getEndTime());
        for (int i = 0; i < reminderValues.length; i++) {
            if (reminderValues[i] == event.getReminderMinutes()) {
                spinnerReminder.setSelection(i);
            }
        }
    }

    private void save() {
        String title = Validators.text(etTitle);
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_required));
            return;
        }
        if (!end.isAfter(start)) {
            Toast.makeText(this, R.string.error_time_order, Toast.LENGTH_LONG).show();
            return;
        }
        String location = Validators.text(etLocation);
        EventRequest request = new EventRequest(title, selectedType(), subjectSpinner.getSelectedId(),
                DateUtils.toApi(date), DateUtils.toApi(start), DateUtils.toApi(end),
                location.isEmpty() ? null : location,
                reminderValues[spinnerReminder.getSelectedItemPosition()]);

        btnSave.setEnabled(false);
        ApiCallback<PlanningEvent> callback = new ApiCallback<PlanningEvent>(this) {
            @Override
            public void onFinish() {
                btnSave.setEnabled(true);
            }

            @Override
            public void onSuccess(PlanningEvent saved) {
                ReminderScheduler.scheduleEvent(EventFormActivity.this, saved);
                finish();
            }
        };
        if (existing != null) {
            api.updateEvent(existing.getId(), request).enqueue(callback);
        } else {
            api.createEvent(request).enqueue(callback);
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.event_delete_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) ->
                        api.deleteEvent(existing.getId()).enqueue(new ApiCallback<Void>(this) {
                            @Override
                            public void onSuccess(Void body) {
                                ReminderScheduler.cancel(EventFormActivity.this,
                                        ReminderScheduler.KIND_EVENT, existing.getId());
                                finish();
                            }
                        }))
                .show();
    }

    private void pickDate() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            date = LocalDate.of(year, month + 1, day);
            showDateTime();
        }, date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth()).show();
    }

    private void pickTime(boolean isStart) {
        LocalTime initial = isStart ? start : end;
        new TimePickerDialog(this, (view, hour, minute) -> {
            LocalTime picked = LocalTime.of(hour, minute);
            if (isStart) {
                start = picked;
            } else {
                end = picked;
            }
            showDateTime();
        }, initial.getHour(), initial.getMinute(), DateFormat.is24HourFormat(this)).show();
    }

    private void showDateTime() {
        tvDate.setText(DateUtils.formatDayLong(date));
        tvStart.setText(DateUtils.formatTime(start));
        tvEnd.setText(DateUtils.formatTime(end));
    }

    private EventType selectedType() {
        int checked = rgType.getCheckedRadioButtonId();
        if (checked == R.id.rb_exam) {
            return EventType.EXAM;
        }
        return checked == R.id.rb_revision ? EventType.REVISION : EventType.COURSE;
    }

    private static int radioFor(EventType type) {
        switch (type) {
            case EXAM: return R.id.rb_exam;
            case REVISION: return R.id.rb_revision;
            default: return R.id.rb_course;
        }
    }
}
