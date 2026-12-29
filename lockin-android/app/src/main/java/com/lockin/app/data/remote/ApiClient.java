package com.lockin.app.data.remote;

import android.content.Context;

import com.lockin.app.BuildConfig;
import com.lockin.app.data.local.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Builds the single Retrofit instance of the app. */
public final class ApiClient {

    private static final int TIMEOUT_SECONDS = 15;
    private static LockInApi api;

    private ApiClient() {
    }

    public static synchronized LockInApi get(Context context) {
        if (api == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(new SessionManager(context)))
                    .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL)
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(LockInApi.class);
        }
        return api;
    }
}
