package com.lockin.app.ui.subjects;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.lockin.app.R;
import com.lockin.app.data.model.Subject;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.data.remote.LockInApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Fills a Spinner with "No subject" + the user's subjects (task and event forms). */
public class SubjectSpinner {

    private final Spinner spinner;
    private final List<Subject> subjects = new ArrayList<>();

    public SubjectSpinner(Spinner spinner) {
        this.spinner = spinner;
    }

    /** Loads the subjects, then selects {@code selectedId} (null = no subject). */
    public void load(Activity activity, LockInApi api, Long selectedId) {
        api.getSubjects().enqueue(new ApiCallback<List<Subject>>(activity) {
            @Override
            public void onSuccess(List<Subject> body) {
                subjects.clear();
                subjects.addAll(body);
                List<String> names = new ArrayList<>();
                names.add(activity.getString(R.string.no_subject));
                for (Subject subject : subjects) {
                    names.add(subject.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, R.layout.item_spinner, names);
                adapter.setDropDownViewResource(R.layout.item_spinner);
                spinner.setAdapter(adapter);
                select(selectedId);
            }
        });
    }

    public void select(Long subjectId) {
        for (int i = 0; i < subjects.size(); i++) {
            if (Objects.equals(subjects.get(i).getId(), subjectId)) {
                spinner.setSelection(i + 1);
                return;
            }
        }
        spinner.setSelection(0);
    }

    /** Selected subject id, or null for "No subject". */
    public Long getSelectedId() {
        int position = spinner.getSelectedItemPosition();
        return position <= 0 || position > subjects.size() ? null : subjects.get(position - 1).getId();
    }
}
