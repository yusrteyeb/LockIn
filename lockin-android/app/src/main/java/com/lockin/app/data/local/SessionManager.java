package com.lockin.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.lockin.app.data.model.AuthResponse;

/** Keeps the login token and the user's name in SharedPreferences. */
public class SessionManager {

    private static final String PREFS = "lockin_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "full_name";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void save(AuthResponse auth) {
        prefs.edit()
                .putString(KEY_TOKEN, auth.getToken())
                .putString(KEY_NAME, auth.getUser().getFullName())
                .apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getFullName() {
        return prefs.getString(KEY_NAME, "");
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
