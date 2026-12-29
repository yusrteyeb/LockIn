package com.lockin.app.ui.tasks;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lockin.app.R;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.model.TaskStatus;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.ui.base.BaseActivity;
import com.lockin.app.ui.widget.SegmentedControl;

import java.util.List;

/** All tasks, filtered by status: All / To do / In progress / Done. */
public class TaskListActivity extends BaseActivity {

    /** Same order as the segments. null = no filter. */
    private static final TaskStatus[] FILTERS = {null, TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.DONE};

    private SegmentedControl segmentFilter;
    private TaskAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);
        setupTopBar(R.string.tasks_title);

        tvEmpty = findViewById(R.id.tv_empty);
        progress = findViewById(R.id.progress);

        segmentFilter = findViewById(R.id.segment_filter);
        segmentFilter.setOptions(getString(R.string.filter_all), getString(R.string.filter_todo),
                getString(R.string.filter_in_progress), getString(R.string.filter_done));
        segmentFilter.setOnSegmentSelectedListener(index -> loadTasks());

        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onTaskClick(Task task) {
                TaskActions.openEditor(TaskListActivity.this, task);
            }

            @Override
            public void onToggleDone(Task task) {
                TaskActions.toggleDone(TaskListActivity.this, api, task, TaskListActivity.this::loadTasks);
            }
        });
        RecyclerView rvTasks = findViewById(R.id.rv_tasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);

        findViewById(R.id.btn_add).setOnClickListener(v ->
                startActivity(new Intent(this, TaskFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        progress.setVisibility(View.VISIBLE);
        TaskStatus filter = FILTERS[segmentFilter.getSelectedIndex()];
        api.getTasks(filter, null).enqueue(new ApiCallback<List<Task>>(this) {
            @Override
            public void onFinish() {
                progress.setVisibility(View.GONE);
            }

            @Override
            public void onSuccess(List<Task> tasks) {
                adapter.submit(tasks);
                tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }
}
