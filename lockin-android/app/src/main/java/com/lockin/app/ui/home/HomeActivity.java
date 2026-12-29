package com.lockin.app.ui.home;

import android.Manifest;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.lockin.app.R;
import com.lockin.app.data.model.Overview;
import com.lockin.app.data.model.Subject;
import com.lockin.app.data.model.SubjectProgress;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.data.remote.LocalNetwork;
import com.lockin.app.notification.NotificationHelper;
import com.lockin.app.ui.auth.LoginActivity;
import com.lockin.app.ui.base.BaseNavActivity;
import com.lockin.app.ui.stats.StatisticsActivity;
import com.lockin.app.ui.subjects.SubjectFormDialog;
import com.lockin.app.ui.tasks.TaskActions;
import com.lockin.app.ui.tasks.TaskAdapter;
import com.lockin.app.ui.tasks.TaskListActivity;
import com.lockin.app.ui.widget.MultiRingView;
import com.lockin.app.util.ColorUtils;
import com.lockin.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Home tab: welcome, weekly progress rings, subjects and recent tasks. */
public class HomeActivity extends BaseNavActivity {

    private static final int RECENT_TASKS = 5;

    private MultiRingView rings;
    private LinearLayout layoutLegend;
    private TextView tvNoProgress;
    private TextView tvToday;
    private TextView tvNoTasks;
    private SubjectChipAdapter subjectAdapter;
    private TaskAdapter recentAdapter;

    private final ActivityResultLauncher<String[]> permissions =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (Boolean.FALSE.equals(result.get(LocalNetwork.PERMISSION))) {
                    Toast.makeText(this, R.string.error_local_network, Toast.LENGTH_LONG).show();
                } else if (result.containsKey(LocalNetwork.PERMISSION)) {
                    loadAll(); // the first calls failed without the permission
                }
                if (Boolean.FALSE.equals(result.get(Manifest.permission.POST_NOTIFICATIONS))) {
                    Toast.makeText(this, R.string.notifications_disabled, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        setupBottomNav();

        String name = session.getFullName();
        ((TextView) findViewById(R.id.tv_name)).setText(name);
        TextView tvAvatar = findViewById(R.id.tv_avatar);
        tvAvatar.setText(name.isEmpty() ? "" : name.substring(0, 1).toUpperCase(Locale.getDefault()));
        tvAvatar.setOnClickListener(v -> confirmLogout());

        rings = findViewById(R.id.rings);
        layoutLegend = findViewById(R.id.layout_legend);
        tvNoProgress = findViewById(R.id.tv_no_progress);
        tvToday = findViewById(R.id.tv_today);
        tvNoTasks = findViewById(R.id.tv_no_tasks);

        subjectAdapter = new SubjectChipAdapter(new SubjectChipAdapter.Listener() {
            @Override
            public void onAddSubject() {
                SubjectFormDialog.show(HomeActivity.this, api, null, HomeActivity.this::loadAll);
            }

            @Override
            public void onSubjectClick(Subject subject) {
                startActivity(StatisticsActivity.forSubject(HomeActivity.this, subject));
            }

            @Override
            public void onSubjectLongClick(Subject subject) {
                SubjectFormDialog.showOptions(HomeActivity.this, api, subject, HomeActivity.this::loadAll);
            }
        });
        RecyclerView rvSubjects = findViewById(R.id.rv_subjects);
        rvSubjects.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSubjects.setAdapter(subjectAdapter);

        recentAdapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onTaskClick(Task task) {
                TaskActions.openEditor(HomeActivity.this, task);
            }

            @Override
            public void onToggleDone(Task task) {
                TaskActions.toggleDone(HomeActivity.this, api, task, HomeActivity.this::loadAll);
            }
        });
        RecyclerView rvRecent = findViewById(R.id.rv_recent);
        rvRecent.setLayoutManager(new LinearLayoutManager(this));
        rvRecent.setAdapter(recentAdapter);

        findViewById(R.id.link_see_all).setOnClickListener(v ->
                startActivity(new Intent(this, TaskListActivity.class)));

        askPermissions();
    }

    @Override
    protected int currentTabId() {
        return R.id.nav_home;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAll();
    }

    private void loadAll() {
        loadOverview();
        loadSubjects();
        loadRecentTasks();
    }

    private void loadOverview() {
        api.getOverview().enqueue(new ApiCallback<Overview>(this) {
            @Override
            public void onSuccess(Overview overview) {
                showOverview(overview);
            }
        });
    }

    private void loadSubjects() {
        api.getSubjects().enqueue(new ApiCallback<List<Subject>>(this) {
            @Override
            public void onSuccess(List<Subject> subjects) {
                subjectAdapter.submit(subjects);
            }
        });
    }

    private void loadRecentTasks() {
        api.getTasks(null, null).enqueue(new ApiCallback<List<Task>>(this) {
            @Override
            public void onSuccess(List<Task> tasks) {
                // The backend sorts open tasks first.
                recentAdapter.submit(tasks.subList(0, Math.min(RECENT_TASKS, tasks.size())));
                tvNoTasks.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void showOverview(Overview overview) {
        List<MultiRingView.Ring> ringData = new ArrayList<>();
        layoutLegend.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (SubjectProgress progress : overview.getSubjectsProgress()) {
            int color = ColorUtils.parse(progress.getColorHex(), getColor(R.color.accent_cyan));
            ringData.add(new MultiRingView.Ring(color, progress.getPercent() / 100f));

            View line = inflater.inflate(R.layout.item_legend, layoutLegend, false);
            line.findViewById(R.id.dot).setBackgroundTintList(ColorStateList.valueOf(color));
            ((TextView) line.findViewById(R.id.tv_label)).setText(
                    getString(R.string.legend_percent, progress.getName(), progress.getPercent()));
            layoutLegend.addView(line);
        }
        rings.setRings(ringData);
        tvNoProgress.setVisibility(ringData.isEmpty() ? View.VISIBLE : View.GONE);
        int rounds = overview.getTodayFocusRounds();
        tvToday.setText(getResources().getQuantityString(R.plurals.home_today_focus, rounds, rounds,
                DateUtils.formatDuration(this, overview.getTodayFocusMinutes())));
    }

    /** Notifications (Android 13+) and local network access (Android 17+). */
    private void askPermissions() {
        List<String> missing = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.canNotify(this)) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (LocalNetwork.isMissing(this)) {
            missing.add(LocalNetwork.PERMISSION);
        }
        if (!missing.isEmpty()) {
            permissions.launch(missing.toArray(new String[0]));
        }
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.cd_logout, (d, w) -> logout())
                .show();
    }

    /** Invalidates the token on the server, then forgets it locally whatever the answer. */
    private void logout() {
        api.logout().enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                LoginActivity.signOut(HomeActivity.this);
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                LoginActivity.signOut(HomeActivity.this);
            }
        });
    }
}
