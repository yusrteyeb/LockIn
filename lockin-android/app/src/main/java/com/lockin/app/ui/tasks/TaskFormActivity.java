package com.lockin.app.ui.tasks;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.lockin.app.R;
import com.lockin.app.data.model.Priority;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.model.TaskRequest;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.notification.ReminderScheduler;
import com.lockin.app.ui.base.BaseActivity;
import com.lockin.app.ui.subjects.SubjectSpinner;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Validators;

import java.time.LocalDate;

/** Create a task, or edit / delete one when started with {@link #EXTRA_TASK_ID}. */
public class TaskFormActivity extends BaseActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private static final int MIN_POMODOROS = 1;
    private static final int MAX_POMODOROS = 20;
    private static final String STATE_DUE_DATE = "due_date";
    private static final String STATE_POMODOROS = "pomodoros";
    private static final String STATE_SUBJECT = "subject_id";

    private EditText etTitle;
    private EditText etDescription;
    private RadioGroup rgPriority;
    private TextView tvDueDate;
    private TextView tvPomodoros;
    private Button btnSave;
    private SubjectSpinner subjectSpinner;

    private long taskId;
    private LocalDate dueDate;
    private int pomodoros = MIN_POMODOROS;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);
        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, 0);
        boolean editing = taskId > 0;
        setupTopBar(editing ? R.string.task_edit : R.string.task_new);

        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        rgPriority = findViewById(R.id.rg_priority);
        tvDueDate = findViewById(R.id.tv_due_date);
        tvPomodoros = findViewById(R.id.tv_pomodoros);
        btnSave = findViewById(R.id.btn_save);
        subjectSpinner = new SubjectSpinner((Spinner) findViewById(R.id.spinner_subject));

        tvDueDate.setOnClickListener(v -> pickDueDate());
        findViewById(R.id.btn_clear_date).setOnClickListener(v -> setDueDate(null));
        findViewById(R.id.btn_minus).setOnClickListener(v -> setPomodoros(pomodoros - 1));
        findViewById(R.id.btn_plus).setOnClickListener(v -> setPomodoros(pomodoros + 1));
        btnSave.setOnClickListener(v -> save());

        Button btnDelete = findViewById(R.id.btn_delete);
        btnDelete.setVisibility(editing ? View.VISIBLE : View.GONE);
        btnDelete.setOnClickListener(v -> confirmDelete());

        if (savedInstanceState != null) {
            // Rotation: the EditTexts and RadioGroup restore themselves; restore the rest.
            setDueDate(DateUtils.parseDate(savedInstanceState.getString(STATE_DUE_DATE)));
            setPomodoros(savedInstanceState.getInt(STATE_POMODOROS, MIN_POMODOROS));
            long subjectId = savedInstanceState.getLong(STATE_SUBJECT, 0);
            subjectSpinner.load(this, api, subjectId > 0 ? subjectId : null);
        } else if (editing) {
            loadTask();
        } else {
            setDueDate(null);
            setPomodoros(MIN_POMODOROS);
            subjectSpinner.load(this, api, null);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DUE_DATE, DateUtils.toApi(dueDate));
        outState.putInt(STATE_POMODOROS, pomodoros);
        Long subjectId = subjectSpinner.getSelectedId();
        outState.putLong(STATE_SUBJECT, subjectId == null ? 0 : subjectId);
    }

    private void loadTask() {
        api.getTask(taskId).enqueue(new ApiCallback<Task>(this) {
            @Override
            public void onSuccess(Task task) {
                etTitle.setText(task.getTitle());
                etDescription.setText(task.getDescription());
                rgPriority.check(radioFor(task.getPriority()));
                setDueDate(DateUtils.parseDate(task.getDueDate()));
                setPomodoros(task.getEstimatedPomodoros());
                subjectSpinner.load(TaskFormActivity.this, api, task.getSubjectId());
            }

            @Override
            public void onError(int httpCode, String message) {
                super.onError(httpCode, message);
                finish();
            }
        });
    }

    private void save() {
        String title = Validators.text(etTitle);
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_required));
            return;
        }
        String description = Validators.text(etDescription);
        TaskRequest request = new TaskRequest(title, description.isEmpty() ? null : description,
                subjectSpinner.getSelectedId(), selectedPriority(), DateUtils.toApi(dueDate), pomodoros);

        btnSave.setEnabled(false);
        ApiCallback<Task> callback = new ApiCallback<Task>(this) {
            @Override
            public void onFinish() {
                btnSave.setEnabled(true);
            }

            @Override
            public void onSuccess(Task saved) {
                ReminderScheduler.scheduleTask(TaskFormActivity.this, saved);
                finish();
            }
        };
        if (taskId > 0) {
            api.updateTask(taskId, request).enqueue(callback);
        } else {
            api.createTask(request).enqueue(callback);
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.task_delete_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) ->
                        api.deleteTask(taskId).enqueue(new ApiCallback<Void>(this) {
                            @Override
                            public void onSuccess(Void body) {
                                ReminderScheduler.cancel(TaskFormActivity.this, ReminderScheduler.KIND_TASK, taskId);
                                finish();
                            }
                        }))
                .show();
    }

    private void pickDueDate() {
        LocalDate initial = dueDate != null ? dueDate : LocalDate.now();
        // DatePickerDialog months are 0-based, java.time months are 1-based.
        new DatePickerDialog(this, (view, year, month, day) -> setDueDate(LocalDate.of(year, month + 1, day)),
                initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth()).show();
    }

    private void setDueDate(LocalDate date) {
        dueDate = date;
        tvDueDate.setText(date == null ? getString(R.string.no_due_date) : DateUtils.formatDate(date));
    }

    private void setPomodoros(int value) {
        pomodoros = Math.max(MIN_POMODOROS, Math.min(MAX_POMODOROS, value));
        tvPomodoros.setText(String.valueOf(pomodoros));
    }

    private Priority selectedPriority() {
        int checked = rgPriority.getCheckedRadioButtonId();
        if (checked == R.id.rb_high) {
            return Priority.HIGH;
        }
        return checked == R.id.rb_low ? Priority.LOW : Priority.MEDIUM;
    }

    private static int radioFor(Priority priority) {
        switch (priority) {
            case HIGH: return R.id.rb_high;
            case LOW: return R.id.rb_low;
            default: return R.id.rb_medium;
        }
    }
}
