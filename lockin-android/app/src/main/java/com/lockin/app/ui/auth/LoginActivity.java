package com.lockin.app.ui.auth;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.annotation.Nullable;

import com.lockin.app.R;
import com.lockin.app.data.local.SessionManager;
import com.lockin.app.data.local.TimerStateStore;
import com.lockin.app.data.model.AuthResponse;
import com.lockin.app.data.model.LoginRequest;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.data.remote.LocalNetwork;
import com.lockin.app.notification.NotificationHelper;
import com.lockin.app.notification.ReminderScheduler;
import com.lockin.app.ui.base.BaseActivity;
import com.lockin.app.ui.home.HomeActivity;
import com.lockin.app.util.Validators;

/** Launcher screen. Goes straight to Home when a session is already saved. */
public class LoginActivity extends BaseActivity {

    private static final int HTTP_UNAUTHORIZED = 401;

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private ProgressBar progress;

    private final ActivityResultLauncher<String> localNetworkPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this, R.string.error_local_network, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (session.isLoggedIn()) {
            openHome(this);
            return;
        }
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.link_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        if (LocalNetwork.isMissing(this)) {
            localNetworkPermission.launch(LocalNetwork.PERMISSION);
        }
    }

    @Override
    public boolean requiresLogin() {
        return false;
    }

    private void login() {
        String email = Validators.text(etEmail);
        String password = etPassword.getText().toString();
        if (!Validators.isEmail(email)) {
            etEmail.setError(getString(R.string.error_email));
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_required));
            return;
        }
        setLoading(true);
        api.login(new LoginRequest(email, password)).enqueue(new ApiCallback<AuthResponse>(this) {
            @Override
            public void onFinish() {
                setLoading(false);
            }

            @Override
            public void onSuccess(AuthResponse body) {
                session.save(body);
                openHome(LoginActivity.this);
            }

            @Override
            public void onError(int httpCode, String message) {
                super.onError(httpCode, httpCode == HTTP_UNAUTHORIZED ? getString(R.string.error_login) : message);
            }
        });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    /** Opens Home as the only screen of the task. */
    static void openHome(Activity from) {
        from.startActivity(new Intent(from, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        from.finish();
    }

    /** Forgets the session and any running timer, then shows Login. */
    public static void signOut(Activity from) {
        new SessionManager(from).clear();
        new TimerStateStore(from).clear();
        ReminderScheduler.cancelFocusEnd(from);
        NotificationHelper.cancel(from, NotificationHelper.ID_DISTRACTION);
        from.startActivity(new Intent(from, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        from.finish();
    }
}
