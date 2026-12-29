package com.lockin.app.notification;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.lockin.app.R;
import com.lockin.app.data.model.PlanningEvent;
import com.lockin.app.data.model.SessionType;
import com.lockin.app.data.model.Task;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Labels;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Schedules the reminders with AlarmManager. When an alarm fires,
 * {@link ReminderReceiver} shows the notification.
 */
public final class ReminderScheduler {

    public static final int KIND_EVENT = 1;
    public static final int KIND_TASK = 2;
    public static final int KIND_FOCUS = 3;

    static final String EXTRA_KIND = "kind";
    static final String EXTRA_ID = "id";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_TEXT = "text";

    /** Task reminders fire at 9:00 on the due date. */
    private static final LocalTime TASK_REMINDER_TIME = LocalTime.of(9, 0);
    private static final long FOCUS_ID = 0;

    private ReminderScheduler() {
    }

    /** (Re)schedules the reminder of an event, or cancels it when the event has none. */
    public static void scheduleEvent(Context context, PlanningEvent event) {
        cancel(context, KIND_EVENT, event.getId());
        LocalDate date = DateUtils.parseDate(event.getDate());
        if (event.getReminderMinutes() <= 0 || date == null) {
            return;
        }
        LocalTime start = DateUtils.parseTime(event.getStartTime());
        long triggerAt = DateUtils.toMillis(date, start) - event.getReminderMinutes() * 60_000L;
        String text = context.getString(R.string.notif_event_text,
                Labels.eventType(context, event.getType()), DateUtils.formatTime(start));
        schedule(context, KIND_EVENT, event.getId(), triggerAt, event.getTitle(), text);
    }

    /** (Re)schedules the reminder of a task on its due date. */
    public static void scheduleTask(Context context, Task task) {
        cancel(context, KIND_TASK, task.getId());
        LocalDate due = DateUtils.parseDate(task.getDueDate());
        if (task.isDone() || due == null) {
            return;
        }
        schedule(context, KIND_TASK, task.getId(), DateUtils.toMillis(due, TASK_REMINDER_TIME),
                context.getString(R.string.notif_task_title), task.getTitle());
    }

    /** Alarm for the end of the running Pomodoro phase (works even if the app is closed). */
    public static void scheduleFocusEnd(Context context, long endAtMillis, SessionType phase) {
        String text = context.getString(phase == SessionType.FOCUS
                ? R.string.notif_focus_end_text : R.string.notif_break_end_text);
        schedule(context, KIND_FOCUS, FOCUS_ID, endAtMillis,
                context.getString(R.string.notif_focus_end_title), text);
    }

    public static void cancelFocusEnd(Context context) {
        cancel(context, KIND_FOCUS, FOCUS_ID);
    }

    public static void cancel(Context context, int kind, long id) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        alarms.cancel(pendingIntent(context, kind, id, null, null));
    }

    // Exact alarms come from USE_EXACT_ALARM / SCHEDULE_EXACT_ALARM (manifest). The check stays
    // as a safety net: if the user revokes it, an inexact alarm is used instead of crashing.
    @SuppressLint("MissingPermission")
    private static void schedule(Context context, int kind, long id, long triggerAtMillis,
                                 String title, String text) {
        if (triggerAtMillis <= System.currentTimeMillis()) {
            return; // already in the past
        }
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PendingIntent intent = pendingIntent(context, kind, id, title, text);
        boolean exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms();
        if (exactAllowed) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, intent);
        } else {
            // Without the "exact alarm" permission Android may deliver it late.
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, intent);
        }
    }

    private static PendingIntent pendingIntent(Context context, int kind, long id, String title, String text) {
        Intent intent = new Intent(context, ReminderReceiver.class)
                .putExtra(EXTRA_KIND, kind)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_TEXT, text);
        return PendingIntent.getBroadcast(context, requestCode(kind, id), intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** One distinct request code per (kind, id) so alarms don't replace each other. */
    private static int requestCode(int kind, long id) {
        return (int) (id * 4 + kind);
    }
}
