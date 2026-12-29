package com.lockin.app.ui.stats;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lockin.app.R;
import com.lockin.app.data.local.SettingsManager;
import com.lockin.app.data.model.BreakdownItem;
import com.lockin.app.data.model.Stats;
import com.lockin.app.data.model.StatsRange;
import com.lockin.app.data.model.Subject;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.ui.base.BaseNavActivity;
import com.lockin.app.ui.widget.BarChartView;
import com.lockin.app.ui.widget.RingProgressView;
import com.lockin.app.ui.widget.SegmentedControl;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Labels;

import java.util.ArrayList;
import java.util.List;

/** Statistics tab: Day / Week / Month, for all subjects or for one (opened from Home). */
public class StatisticsActivity extends BaseNavActivity {

    private static final String EXTRA_SUBJECT_ID = "subject_id";
    private static final String EXTRA_SUBJECT_NAME = "subject_name";
    private static final StatsRange[] RANGES = {StatsRange.DAY, StatsRange.WEEK, StatsRange.MONTH};

    private SegmentedControl segmentRange;
    private RingProgressView ringRounds;
    private TextView tvRounds;
    private TextView tvFocusTime;
    private TextView tvTasksDone;
    private TextView tvDistractions;
    private BarChartView chart;
    private SettingsManager settings;

    private Long subjectId;

    /** Intent to show the statistics of one subject. */
    public static Intent forSubject(Context context, Subject subject) {
        return new Intent(context, StatisticsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                .putExtra(EXTRA_SUBJECT_ID, subject.getId())
                .putExtra(EXTRA_SUBJECT_NAME, subject.getName());
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        setupBottomNav();
        settings = new SettingsManager(this);

        segmentRange = findViewById(R.id.segment_range);
        segmentRange.setOptions(getString(R.string.range_day), getString(R.string.range_week),
                getString(R.string.range_month));
        segmentRange.setSelectedIndex(1); // week, like the mock-up
        segmentRange.setOnSegmentSelectedListener(index -> loadStats());

        ringRounds = findViewById(R.id.ring_rounds);
        tvRounds = findViewById(R.id.tv_rounds);
        tvFocusTime = findViewById(R.id.tv_focus_time);
        tvTasksDone = findViewById(R.id.tv_tasks_done);
        tvDistractions = findViewById(R.id.tv_distractions);
        chart = findViewById(R.id.chart);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        readSubjectFilter();
    }

    @Override
    protected int currentTabId() {
        return R.id.nav_stats;
    }

    /** Brought back to the front by the bottom bar (no subject) or by Home (a subject). */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readSubjectFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void readSubjectFilter() {
        Intent intent = getIntent();
        subjectId = intent.hasExtra(EXTRA_SUBJECT_ID) ? intent.getLongExtra(EXTRA_SUBJECT_ID, 0) : null;
        TextView title = findViewById(R.id.tv_bar_title);
        if (subjectId != null) {
            title.setText(intent.getStringExtra(EXTRA_SUBJECT_NAME));
        } else {
            title.setText(R.string.stats_title);
        }
        findViewById(R.id.btn_back).setVisibility(subjectId != null ? View.VISIBLE : View.INVISIBLE);
    }

    private void loadStats() {
        api.getStats(RANGES[segmentRange.getSelectedIndex()], subjectId).enqueue(new ApiCallback<Stats>(this) {
            @Override
            public void onSuccess(Stats stats) {
                show(stats);
            }
        });
    }

    private void show(Stats stats) {
        int goal = settings.getDailyGoal() * stats.getDays();
        tvRounds.setText(getString(R.string.value_fraction, stats.getFocusRounds(), goal));
        ringRounds.setProgress(goal == 0 ? 0f : (float) stats.getFocusRounds() / goal);
        tvFocusTime.setText(DateUtils.formatDuration(this, stats.getFocusMinutes()));
        tvTasksDone.setText(String.valueOf(stats.getTasksCompleted()));
        tvDistractions.setText(String.valueOf(stats.getDistractions()));

        List<String> labels = new ArrayList<>();
        List<Integer> minutes = new ArrayList<>();
        for (BreakdownItem item : stats.getBreakdown()) {
            labels.add(Labels.chartLabel(this, item.getLabel()));
            minutes.add(item.getMinutes());
        }
        chart.setData(labels, minutes);
    }
}
