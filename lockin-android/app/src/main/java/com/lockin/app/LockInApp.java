package com.lockin.app;

import android.app.Application;

import com.lockin.app.notification.NotificationHelper;

public class LockInApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannels(this);
    }
}
