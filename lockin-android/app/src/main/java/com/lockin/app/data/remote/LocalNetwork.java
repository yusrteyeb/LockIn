package com.lockin.app.data.remote;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

/**
 * Since Android 17 (API 37), an app needs the runtime permission ACCESS_LOCAL_NETWORK to reach
 * private addresses such as the emulator host 10.0.2.2 or the PC's Wi-Fi IP. Without it the
 * connection is silently dropped, so the LockIn backend would be unreachable.
 */
public final class LocalNetwork {

    public static final String PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int ANDROID_17 = 37;

    private LocalNetwork() {
    }

    /** True when the permission must still be granted before the backend can be reached. */
    public static boolean isMissing(Context context) {
        return Build.VERSION.SDK_INT >= ANDROID_17
                && ContextCompat.checkSelfPermission(context, PERMISSION) != PackageManager.PERMISSION_GRANTED;
    }
}
