package com.lockin.app.data.model;

/** Body to create or update a planning event. */
public class EventRequest {
    private final String title;
    private final EventType type;
    private final Long subjectId;
    private final String date;
    private final String startTime;
    private final String endTime;
    private final String location;
    private final int reminderMinutes;

    public EventRequest(String title, EventType type, Long subjectId, String date, String startTime,
                        String endTime, String location, int reminderMinutes) {
        this.title = title;
        this.type = type;
        this.subjectId = subjectId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.reminderMinutes = reminderMinutes;
    }
}
