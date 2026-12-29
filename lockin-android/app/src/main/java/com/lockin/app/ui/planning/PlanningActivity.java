package com.lockin.app.ui.planning;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.lockin.app.R;
import com.lockin.app.data.model.PlanningEvent;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.ui.base.BaseNavActivity;
import com.lockin.app.util.DateUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/** Planning tab: a week strip (Mon → Sun) and the events of the selected day. */
public class PlanningActivity extends BaseNavActivity {

    private static final int DAYS_IN_WEEK = 7;
    private static final String STATE_SELECTED_DAY = "selected_day";

    private LinearLayout weekStrip;
    private TextView tvMonth;
    private TextView tvSelectedDay;
    private TextView tvEmpty;
    private ProgressBar progress;
    private EventAdapter adapter;

    private LocalDate selectedDay = LocalDate.now();
    private final List<PlanningEvent> weekEvents = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_planning);
        setupBottomNav();

        if (savedInstanceState != null) {
            LocalDate saved = DateUtils.parseDate(savedInstanceState.getString(STATE_SELECTED_DAY));
            if (saved != null) {
                selectedDay = saved;
            }
        }

        weekStrip = findViewById(R.id.week_strip);
        tvMonth = findViewById(R.id.tv_month);
        tvSelectedDay = findViewById(R.id.tv_selected_day);
        tvEmpty = findViewById(R.id.tv_empty);
        progress = findViewById(R.id.progress);

        adapter = new EventAdapter(this::openEditor);
        RecyclerView rvEvents = findViewById(R.id.rv_events);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        rvEvents.setAdapter(adapter);

        findViewById(R.id.btn_prev_week).setOnClickListener(v -> changeWeek(-1));
        findViewById(R.id.btn_next_week).setOnClickListener(v -> changeWeek(1));
        findViewById(R.id.btn_add).setOnClickListener(v ->
                startActivity(new Intent(this, EventFormActivity.class)
                        .putExtra(EventFormActivity.EXTRA_DATE, DateUtils.toApi(selectedDay))));
    }

    @Override
    protected int currentTabId() {
        return R.id.nav_planning;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWeek();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SELECTED_DAY, DateUtils.toApi(selectedDay));
    }

    private LocalDate weekStart() {
        return selectedDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private void changeWeek(int direction) {
        selectedDay = selectedDay.plusWeeks(direction);
        loadWeek();
    }

    private void loadWeek() {
        LocalDate from = weekStart();
        tvMonth.setText(DateUtils.formatMonth(selectedDay));
        weekEvents.clear();
        renderWeek();
        progress.setVisibility(View.VISIBLE);
        api.getEvents(DateUtils.toApi(from), DateUtils.toApi(from.plusDays(DAYS_IN_WEEK - 1)))
                .enqueue(new ApiCallback<List<PlanningEvent>>(this) {
                    @Override
                    public void onFinish() {
                        progress.setVisibility(View.GONE);
                    }

                    @Override
                    public void onSuccess(List<PlanningEvent> events) {
                        weekEvents.addAll(events);
                        renderWeek();
                    }
                });
    }

    /** Draws the 7 day cells and the list of the selected day. */
    private void renderWeek() {
        weekStrip.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        String[] dayNames = getResources().getStringArray(R.array.days_short);
        LocalDate start = weekStart();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < DAYS_IN_WEEK; i++) {
            LocalDate day = start.plusDays(i);
            View cell = inflater.inflate(R.layout.item_day, weekStrip, false);
            TextView tvName = cell.findViewById(R.id.tv_day_name);
            TextView tvNumber = cell.findViewById(R.id.tv_day_number);
            tvName.setText(dayNames[i]);
            tvNumber.setText(String.valueOf(day.getDayOfMonth()));

            boolean selected = day.equals(selectedDay);
            cell.setBackgroundResource(selected ? R.drawable.bg_day_selected : 0);
            int textColor = getColor(selected ? R.color.text_on_accent
                    : day.equals(today) ? R.color.accent_cyan : R.color.text_primary);
            tvNumber.setTextColor(textColor);
            tvName.setTextColor(selected ? textColor : getColor(R.color.text_secondary));
            View dot = cell.findViewById(R.id.dot);
            dot.setVisibility(eventsOf(day).isEmpty() ? View.INVISIBLE : View.VISIBLE);
            dot.setBackgroundTintList(ColorStateList.valueOf(getColor(selected ? R.color.text_on_accent : R.color.accent_cyan)));

            cell.setOnClickListener(v -> {
                selectedDay = day;
                renderWeek();
            });
            weekStrip.addView(cell);
        }

        List<PlanningEvent> dayEvents = eventsOf(selectedDay);
        tvSelectedDay.setText(DateUtils.formatDayLong(selectedDay));
        adapter.submit(dayEvents);
        tvEmpty.setVisibility(dayEvents.isEmpty() && progress.getVisibility() != View.VISIBLE
                ? View.VISIBLE : View.GONE);
    }

    private List<PlanningEvent> eventsOf(LocalDate day) {
        String key = DateUtils.toApi(day);
        List<PlanningEvent> result = new ArrayList<>();
        for (PlanningEvent event : weekEvents) {
            if (key.equals(event.getDate())) {
                result.add(event);
            }
        }
        return result;
    }

    private void openEditor(PlanningEvent event) {
        startActivity(new Intent(this, EventFormActivity.class)
                .putExtra(EventFormActivity.EXTRA_EVENT, new Gson().toJson(event)));
    }
}
