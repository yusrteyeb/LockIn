package com.lockin.app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.lockin.app.ui.focus.FocusActivity;
import com.lockin.app.ui.planning.PlanningActivity;
import com.lockin.app.ui.tasks.TaskListActivity;

/** Receives the alarms set by {@link ReminderScheduler} and shows the notification. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int kind = intent.getIntExtra(ReminderScheduler.EXTRA_KIND, 0);
        long id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, 0);
        String title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE);
        String text = intent.getStringExtra(ReminderScheduler.EXTRA_TEXT);

        switch (kind) {
            case ReminderScheduler.KIND_FOCUS:
                NotificationHelper.show(context, NotificationHelper.ID_FOCUS_END,
                        NotificationHelper.CHANNEL_FOCUS, title, text, FocusActivity.class);
                break;
            case ReminderScheduler.KIND_EVENT:
                NotificationHelper.show(context, (int) id * 4 + kind,
                        NotificationHelper.CHANNEL_REMINDERS, title, text, PlanningActivity.class);
                break;
            case ReminderScheduler.KIND_TASK:
                NotificationHelper.show(context, (int) id * 4 + kind,
                        NotificationHelper.CHANNEL_REMINDERS, title, text, TaskListActivity.class);
                break;
            default:
                break;
        }
    }
}
