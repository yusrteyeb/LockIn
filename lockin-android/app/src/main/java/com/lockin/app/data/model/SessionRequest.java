package com.lockin.app.data.model;

/** A finished or abandoned Pomodoro phase sent to the backend. */
public class SessionRequest {
    private final Long taskId;
    private final SessionType type;
    private final int plannedMinutes;
    private final int actualSeconds;
    private final boolean completed;
    private final int distractions;
    private final String startedAt;   // yyyy-MM-dd'T'HH:mm:ss
    private final String endedAt;

    public SessionRequest(Long taskId, SessionType type, int plannedMinutes, int actualSeconds,
                          boolean completed, int distractions, String startedAt, String endedAt) {
        this.taskId = taskId;
        this.type = type;
        this.plannedMinutes = plannedMinutes;
        this.actualSeconds = actualSeconds;
        this.completed = completed;
        this.distractions = distractions;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
    }
}
