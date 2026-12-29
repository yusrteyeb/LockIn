package com.lockin.app.data.model;

import java.util.List;

/** Data of the Home screen. */
public class Overview {
    private List<SubjectProgress> subjectsProgress;
    private int todayFocusRounds;
    private int todayFocusMinutes;

    public List<SubjectProgress> getSubjectsProgress() { return subjectsProgress; }
    public int getTodayFocusRounds() { return todayFocusRounds; }
    public int getTodayFocusMinutes() { return todayFocusMinutes; }
}
