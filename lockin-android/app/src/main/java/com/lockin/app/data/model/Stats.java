package com.lockin.app.data.model;

import java.util.List;

public class Stats {
    private StatsRange range;
    private int days;
    private int focusRounds;
    private int focusMinutes;
    private int tasksCompleted;
    private int distractions;
    private List<BreakdownItem> breakdown;

    public StatsRange getRange() { return range; }
    public int getDays() { return days; }
    public int getFocusRounds() { return focusRounds; }
    public int getFocusMinutes() { return focusMinutes; }
    public int getTasksCompleted() { return tasksCompleted; }
    public int getDistractions() { return distractions; }
    public List<BreakdownItem> getBreakdown() { return breakdown; }
}
