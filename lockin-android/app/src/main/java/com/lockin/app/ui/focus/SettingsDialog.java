package com.lockin.app.ui.focus;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.lockin.app.R;
import com.lockin.app.data.local.SettingsManager;
import com.lockin.app.util.Validators;

/** Dialog to change the Pomodoro durations, rounds per cycle and daily goal. */
public final class SettingsDialog {

    private SettingsDialog() {
    }

    public static void show(Activity activity, SettingsManager settings, Runnable onSaved) {
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_settings, null);
        EditText etFocus = content.findViewById(R.id.et_focus);
        EditText etShort = content.findViewById(R.id.et_short);
        EditText etLong = content.findViewById(R.id.et_long);
        EditText etRounds = content.findViewById(R.id.et_rounds);
        EditText etGoal = content.findViewById(R.id.et_goal);

        etFocus.setText(String.valueOf(settings.getFocusMinutes()));
        etShort.setText(String.valueOf(settings.getShortBreakMinutes()));
        etLong.setText(String.valueOf(settings.getLongBreakMinutes()));
        etRounds.setText(String.valueOf(settings.getRoundsPerCycle()));
        etGoal.setText(String.valueOf(settings.getDailyGoal()));

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.settings_title)
                .setView(content)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int focus = valueInRange(activity, etFocus, SettingsManager.MIN_MINUTES, SettingsManager.MAX_FOCUS);
            int shortBreak = valueInRange(activity, etShort, SettingsManager.MIN_MINUTES, SettingsManager.MAX_BREAK);
            int longBreak = valueInRange(activity, etLong, SettingsManager.MIN_MINUTES, SettingsManager.MAX_BREAK);
            int rounds = valueInRange(activity, etRounds, SettingsManager.MIN_ROUNDS, SettingsManager.MAX_ROUNDS);
            int goal = valueInRange(activity, etGoal, 1, SettingsManager.MAX_GOAL);
            if (focus < 0 || shortBreak < 0 || longBreak < 0 || rounds < 0 || goal < 0) {
                return;
            }
            settings.saveTimer(focus, shortBreak, longBreak, rounds, goal);
            dialog.dismiss();
            onSaved.run();
        }));
        dialog.show();
    }

    /** Returns the number typed, or -1 (and shows an error on the field) when out of range. */
    private static int valueInRange(Activity activity, EditText field, int min, int max) {
        int value = Validators.intOrInvalid(field);
        if (value < min || value > max) {
            field.setError(activity.getString(R.string.error_range, min, max));
            return -1;
        }
        return value;
    }
}
