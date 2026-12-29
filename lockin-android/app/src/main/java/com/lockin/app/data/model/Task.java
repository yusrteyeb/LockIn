package com.lockin.app.data.model;

public class Task {
    private long id;
    private String title;
    private String description;
    private Long subjectId;
    private String subjectName;
    private String subjectColor;
    private Priority priority;
    private TaskStatus status;
    private String dueDate;        // yyyy-MM-dd or null
    private int estimatedPomodoros;
    private int completedPomodoros;

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public String getSubjectColor() { return subjectColor; }
    public Priority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public String getDueDate() { return dueDate; }
    public int getEstimatedPomodoros() { return estimatedPomodoros; }
    public int getCompletedPomodoros() { return completedPomodoros; }

    public boolean isDone() { return status == TaskStatus.DONE; }

    /** Shown by the task Spinner of the Focus screen. */
    @Override
    public String toString() { return title; }
}
