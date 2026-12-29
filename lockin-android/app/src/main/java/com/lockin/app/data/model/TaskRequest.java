package com.lockin.app.data.model;

/** Body to create or update a task. */
public class TaskRequest {
    private final String title;
    private final String description;
    private final Long subjectId;
    private final Priority priority;
    private final String dueDate;
    private final int estimatedPomodoros;

    public TaskRequest(String title, String description, Long subjectId, Priority priority,
                       String dueDate, int estimatedPomodoros) {
        this.title = title;
        this.description = description;
        this.subjectId = subjectId;
        this.priority = priority;
        this.dueDate = dueDate;
        this.estimatedPomodoros = estimatedPomodoros;
    }
}
