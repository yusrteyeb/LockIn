package com.lockin.app.data.model;

public class PlanningEvent {
    private long id;
    private String title;
    private EventType type;
    private Long subjectId;
    private String subjectName;
    private String subjectColor;
    private String date;        // yyyy-MM-dd
    private String startTime;   // HH:mm
    private String endTime;     // HH:mm
    private String location;
    private int reminderMinutes;

    public long getId() { return id; }
    public String getTitle() { return title; }
    public EventType getType() { return type; }
    public Long getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public String getSubjectColor() { return subjectColor; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getLocation() { return location; }
    public int getReminderMinutes() { return reminderMinutes; }
}
