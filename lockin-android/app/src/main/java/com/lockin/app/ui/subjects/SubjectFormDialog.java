package com.lockin.app.ui.subjects;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.lockin.app.R;
import com.lockin.app.data.model.Subject;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.data.remote.LockInApi;
import com.lockin.app.util.ColorUtils;
import com.lockin.app.util.Validators;

/** Dialogs to create, edit and delete a subject. */
public final class SubjectFormDialog {

    private SubjectFormDialog() {
    }

    /** Create (existing == null) or edit a subject. {@code onChanged} runs after a successful save. */
    public static void show(Activity activity, LockInApi api, @Nullable Subject existing, Runnable onChanged) {
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_subject, null);
        EditText etName = content.findViewById(R.id.et_name);
        LinearLayout colorRow = content.findViewById(R.id.color_row);
        int[] colors = loadColors(activity);
        int[] selected = {0};

        if (existing != null) {
            etName.setText(existing.getName());
            int current = ColorUtils.parse(existing.getColorHex(), colors[0]);
            for (int i = 0; i < colors.length; i++) {
                if ((colors[i] & 0xFFFFFF) == (current & 0xFFFFFF)) {
                    selected[0] = i;
                }
            }
        }
        buildColorChoices(activity, colorRow, colors, selected);

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(existing == null ? R.string.subject_new : R.string.subject_edit)
                .setView(content)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        // Validate before closing: override the positive button once the dialog is shown.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = Validators.text(etName);
            if (name.isEmpty()) {
                etName.setError(activity.getString(R.string.error_required));
                return;
            }
            Subject body = new Subject(name, ColorUtils.toHex(colors[selected[0]]));
            ApiCallback<Subject> callback = new ApiCallback<Subject>(activity) {
                @Override
                public void onSuccess(Subject saved) {
                    dialog.dismiss();
                    onChanged.run();
                }
            };
            if (existing == null) {
                api.createSubject(body).enqueue(callback);
            } else {
                api.updateSubject(existing.getId(), body).enqueue(callback);
            }
        }));
        dialog.show();
    }

    /** Long-press menu of a subject: edit or delete. */
    public static void showOptions(Activity activity, LockInApi api, Subject subject, Runnable onChanged) {
        String[] options = {activity.getString(R.string.btn_edit), activity.getString(R.string.btn_delete)};
        new MaterialAlertDialogBuilder(activity)
                .setTitle(subject.getName())
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        show(activity, api, subject, onChanged);
                    } else {
                        confirmDelete(activity, api, subject, onChanged);
                    }
                })
                .show();
    }

    private static void confirmDelete(Activity activity, LockInApi api, Subject subject, Runnable onChanged) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(subject.getName())
                .setMessage(R.string.subject_delete_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) ->
                        api.deleteSubject(subject.getId()).enqueue(new ApiCallback<Void>(activity) {
                            @Override
                            public void onSuccess(Void body) {
                                onChanged.run();
                            }
                        }))
                .show();
    }

    private static void buildColorChoices(Activity activity, LinearLayout row, int[] colors, int[] selected) {
        int size = activity.getResources().getDimensionPixelSize(R.dimen.color_choice);
        int gap = activity.getResources().getDimensionPixelSize(R.dimen.spacing_s);
        for (int i = 0; i < colors.length; i++) {
            View choice = new View(activity);
            choice.setBackground(colorChoice(activity, colors[i]));
            choice.setSelected(i == selected[0]);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(gap);
            final int index = i;
            choice.setOnClickListener(v -> {
                selected[0] = index;
                for (int c = 0; c < row.getChildCount(); c++) {
                    row.getChildAt(c).setSelected(c == index);
                }
            });
            row.addView(choice, params);
        }
    }

    /** Coloured circle, with a white ring when selected. */
    private static StateListDrawable colorChoice(Activity activity, int color) {
        GradientDrawable normal = new GradientDrawable();
        normal.setShape(GradientDrawable.OVAL);
        normal.setColor(color);

        GradientDrawable checked = new GradientDrawable();
        checked.setShape(GradientDrawable.OVAL);
        checked.setColor(color);
        checked.setStroke(activity.getResources().getDimensionPixelSize(R.dimen.spacing_xs) - 1,
                activity.getColor(R.color.text_primary));

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_selected}, checked);
        states.addState(new int[]{}, normal);
        return states;
    }

    private static int[] loadColors(Activity activity) {
        TypedArray array = activity.getResources().obtainTypedArray(R.array.subject_colors);
        int[] colors = new int[array.length()];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = array.getColor(i, 0);
        }
        array.recycle();
        return colors;
    }
}
