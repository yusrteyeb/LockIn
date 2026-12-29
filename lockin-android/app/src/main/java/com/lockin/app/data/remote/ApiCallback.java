package com.lockin.app.data.remote;

import android.app.Activity;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.lockin.app.R;
import com.lockin.app.data.model.ApiError;
import com.lockin.app.ui.auth.LoginActivity;
import com.lockin.app.ui.base.BaseActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Retrofit callback bound to an Activity:
 * <ul>
 *   <li>ignores the answer if the activity has been closed meanwhile,</li>
 *   <li>turns network and HTTP errors into a readable message (a Toast by default),</li>
 *   <li>sends the user back to Login when the token has expired (HTTP 401).</li>
 * </ul>
 */
public abstract class ApiCallback<T> implements Callback<T> {

    private static final int HTTP_UNAUTHORIZED = 401;

    protected final Activity activity;

    protected ApiCallback(Activity activity) {
        this.activity = activity;
    }

    /** Called with the response body (null for empty answers). */
    public abstract void onSuccess(T body);

    /** Called on any failure. Shows a Toast by default. */
    public void onError(int httpCode, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    /** Called before onSuccess / onError: hide loaders, re-enable buttons... */
    public void onFinish() {
    }

    @Override
    public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
        if (isClosed()) {
            return;
        }
        onFinish();
        if (response.isSuccessful()) {
            onSuccess(response.body());
        } else if (response.code() == HTTP_UNAUTHORIZED && needsAccount()) {
            Toast.makeText(activity, R.string.error_session_expired, Toast.LENGTH_LONG).show();
            LoginActivity.signOut(activity);
        } else {
            onError(response.code(), readError(response));
        }
    }

    @Override
    public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
        if (isClosed() || call.isCanceled()) {
            return;
        }
        onFinish();
        onError(0, activity.getString(LocalNetwork.isMissing(activity)
                ? R.string.error_local_network : R.string.error_network));
    }

    /** On Login/Register a 401 just means wrong credentials: only other screens are signed out. */
    private boolean needsAccount() {
        return !(activity instanceof BaseActivity) || ((BaseActivity) activity).requiresLogin();
    }

    private boolean isClosed() {
        return activity.isFinishing() || activity.isDestroyed();
    }

    private String readError(Response<T> response) {
        try (okhttp3.ResponseBody body = response.errorBody()) {
            if (body != null) {
                ApiError error = new Gson().fromJson(body.charStream(), ApiError.class);
                if (error != null && error.getError() != null) {
                    return error.getError();
                }
            }
        } catch (RuntimeException ignored) {
            // not a JSON error body: fall back to the generic message
        }
        return activity.getString(R.string.error_generic);
    }
}
