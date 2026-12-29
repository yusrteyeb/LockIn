package com.lockin.api.focus;

import com.lockin.api.task.Task;
import com.lockin.api.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** One Pomodoro phase (focus or break), recorded when it ends or is abandoned. */
@Entity
@Table(name = "focus_sessions")
public class FocusSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private SessionType type;

    @Column(name = "planned_minutes", nullable = false)
    private int plannedMinutes;

    @Column(name = "actual_seconds", nullable = false)
    private int actualSeconds;

    @Column(nullable = false)
    private boolean completed;

    @Column(nullable = false)
    private int distractions;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at", nullable = false)
    private LocalDateTime endedAt;

    protected FocusSession() {
    }

    public FocusSession(User user, Task task, SessionType type, int plannedMinutes, int actualSeconds,
                        boolean completed, int distractions, LocalDateTime startedAt, LocalDateTime endedAt) {
        this.user = user;
        this.task = task;
        this.type = type;
        this.plannedMinutes = plannedMinutes;
        this.actualSeconds = actualSeconds;
        this.completed = completed;
        this.distractions = distractions;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
    }

    public boolean isCompletedFocus() {
        return completed && type == SessionType.FOCUS;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Task getTask() { return task; }
    public SessionType getType() { return type; }
    public int getPlannedMinutes() { return plannedMinutes; }
    public int getActualSeconds() { return actualSeconds; }
    public boolean isCompleted() { return completed; }
    public int getDistractions() { return distractions; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
}
