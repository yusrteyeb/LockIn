package com.lockin.app.ui.base;

import android.content.Intent;
import android.view.View;

import com.lockin.app.R;
import com.lockin.app.ui.focus.FocusActivity;
import com.lockin.app.ui.home.HomeActivity;
import com.lockin.app.ui.planning.PlanningActivity;
import com.lockin.app.ui.stats.StatisticsActivity;

/**
 * Screen with the bottom bar (Home · Planning · Focus · Statistics).
 * Tabs are separate activities brought to the front with an Intent,
 * so switching tabs never piles up copies of the same screen.
 */
public abstract class BaseNavActivity extends BaseActivity {

    private static final int[] TAB_IDS = {R.id.nav_home, R.id.nav_planning, R.id.nav_focus, R.id.nav_stats};
    private static final Class<?>[] TAB_SCREENS = {
            HomeActivity.class, PlanningActivity.class, FocusActivity.class, StatisticsActivity.class};

    /** True while we open another tab ourselves (used by Focus to tell this apart from a distraction). */
    protected boolean openingAnotherTab;

    /** Id of this screen's tab, e.g. R.id.nav_home. */
    protected abstract int currentTabId();

    /** Call after setContentView(). The layout must include @layout/view_bottom_nav. */
    protected void setupBottomNav() {
        for (int i = 0; i < TAB_IDS.length; i++) {
            View tab = findViewById(TAB_IDS[i]);
            boolean current = TAB_IDS[i] == currentTabId();
            tab.setSelected(current);
            final Class<?> screen = TAB_SCREENS[i];
            tab.setOnClickListener(v -> {
                if (!current) {
                    openTab(screen);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        openingAnotherTab = false;
    }

    private void openTab(Class<?> screen) {
        openingAnotherTab = true;
        startActivity(new Intent(this, screen)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION));
    }
}
