package com.lockin.app.ui.base;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lockin.app.R;
import com.lockin.app.data.local.SessionManager;
import com.lockin.app.data.remote.ApiClient;
import com.lockin.app.data.remote.LockInApi;
import com.lockin.app.ui.auth.LoginActivity;

/**
 * Parent of every screen:
 * <ul>
 *   <li>draws edge-to-edge and keeps the content clear of the status/navigation bars and keyboard,</li>
 *   <li>sends the user to Login if the screen needs an account and nobody is logged in.</li>
 * </ul>
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected LockInApi api;
    protected SessionManager session;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        api = ApiClient.get(this);
        session = new SessionManager(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        if (requiresLogin() && !session.isLoggedIn()) {
            LoginActivity.signOut(this);
        }
    }

    /** Secondary screens: sets the title of @layout/view_top_bar and makes the arrow go back. */
    protected void setupTopBar(int titleRes) {
        ((TextView) findViewById(R.id.tv_bar_title)).setText(titleRes);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    /** Screens available without an account (Login, Register) return false. */
    public boolean requiresLogin() {
        return true;
    }
}
