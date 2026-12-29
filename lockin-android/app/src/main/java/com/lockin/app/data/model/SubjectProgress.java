package com.lockin.app.data.model;

public class SubjectProgress {
    private long subjectId;
    private String name;
    private String colorHex;
    private int doneTasks;
    private int totalTasks;
    private int percent;

    public long getSubjectId() { return subjectId; }
    public String getName() { return name; }
    public String getColorHex() { return colorHex; }
    public int getDoneTasks() { return doneTasks; }
    public int getTotalTasks() { return totalTasks; }
    public int getPercent() { return percent; }
}
