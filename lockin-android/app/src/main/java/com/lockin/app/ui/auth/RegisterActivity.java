package com.lockin.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.annotation.Nullable;

import com.lockin.app.R;
import com.lockin.app.data.model.AuthResponse;
import com.lockin.app.data.model.RegisterRequest;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.ui.base.BaseActivity;
import com.lockin.app.util.Validators;

public class RegisterActivity extends BaseActivity {

    private EditText etFullName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirm;
    private Button btnRegister;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        progress = findViewById(R.id.progress);

        btnRegister.setOnClickListener(v -> register());
        findViewById(R.id.link_login).setOnClickListener(v -> finish());
    }

    @Override
    public boolean requiresLogin() {
        return false;
    }

    private void register() {
        String name = Validators.text(etFullName);
        String email = Validators.text(etEmail);
        String password = etPassword.getText().toString();

        if (name.isEmpty()) {
            etFullName.setError(getString(R.string.error_required));
            return;
        }
        if (!Validators.isName(name)) {
            etFullName.setError(getString(R.string.error_name));
            return;
        }
        if (!Validators.isEmail(email)) {
            etEmail.setError(getString(R.string.error_email));
            return;
        }
        if (password.length() < Validators.MIN_PASSWORD) {
            etPassword.setError(getString(R.string.error_password_short));
            return;
        }
        if (!password.equals(etConfirm.getText().toString())) {
            etConfirm.setError(getString(R.string.error_password_match));
            return;
        }

        setLoading(true);
        api.register(new RegisterRequest(name, email, password)).enqueue(new ApiCallback<AuthResponse>(this) {
            @Override
            public void onFinish() {
                setLoading(false);
            }

            @Override
            public void onSuccess(AuthResponse body) {
                session.save(body);
                LoginActivity.openHome(RegisterActivity.this);
            }
        });
    }

    private void setLoading(boolean loading) {
        btnRegister.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
