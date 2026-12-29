package com.lockin.app.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.lockin.app.R;

/** Creates the notification channels and shows notifications. */
public final class NotificationHelper {

    public static final String CHANNEL_REMINDERS = "reminders";
    public static final String CHANNEL_FOCUS = "focus";

    /** Fixed ids so a new alert replaces the previous one. */
    public static final int ID_DISTRACTION = 1001;
    public static final int ID_FOCUS_END = 1002;

    private NotificationHelper() {
    }

    /** Called once at app start (Android 8+ needs channels). */
    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        NotificationChannel reminders = new NotificationChannel(CHANNEL_REMINDERS,
                context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_DEFAULT);
        reminders.setDescription(context.getString(R.string.channel_reminders_desc));
        NotificationChannel focus = new NotificationChannel(CHANNEL_FOCUS,
                context.getString(R.string.channel_focus), NotificationManager.IMPORTANCE_HIGH);
        focus.setDescription(context.getString(R.string.channel_focus_desc));
        manager.createNotificationChannel(reminders);
        manager.createNotificationChannel(focus);
    }

    /** True when the app is allowed to post notifications (runtime permission on Android 13+). */
    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /** Shows a notification that opens {@code target} (an Activity class) when tapped. */
    public static void show(Context context, int id, String channel, String title, String text,
                            Class<?> target) {
        if (!canNotify(context)) {
            return;
        }
        Intent open = new Intent(context, target)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        PendingIntent tap = PendingIntent.getActivity(context, id, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getColor(R.color.accent_cyan))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(CHANNEL_FOCUS.equals(channel)
                        ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(tap)
                .setAutoCancel(true);
        try {
            NotificationManagerCompat.from(context).notify(id, builder.build());
        } catch (SecurityException ignored) {
            // permission revoked between the check and the call
        }
    }

    public static void cancel(Context context, int id) {
        NotificationManagerCompat.from(context).cancel(id);
    }
}
