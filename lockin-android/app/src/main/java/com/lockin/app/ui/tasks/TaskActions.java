package com.lockin.app.ui.tasks;

import android.app.Activity;
import android.content.Intent;

import com.lockin.app.data.model.StatusRequest;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.model.TaskStatus;
import com.lockin.app.data.remote.ApiCallback;
import com.lockin.app.data.remote.LockInApi;
import com.lockin.app.notification.ReminderScheduler;

/** Task actions shared by Home and the task list. */
public final class TaskActions {

    private TaskActions() {
    }

    /** Done ⇄ not done. A reopened task goes back to "in progress" if pomodoros were spent on it. */
    public static void toggleDone(Activity activity, LockInApi api, Task task, Runnable onChanged) {
        TaskStatus next;
        if (!task.isDone()) {
            next = TaskStatus.DONE;
        } else {
            next = task.getCompletedPomodoros() > 0 ? TaskStatus.IN_PROGRESS : TaskStatus.TODO;
        }
        api.changeTaskStatus(task.getId(), new StatusRequest(next)).enqueue(new ApiCallback<Task>(activity) {
            @Override
            public void onSuccess(Task updated) {
                ReminderScheduler.scheduleTask(activity, updated);
                onChanged.run();
            }
        });
    }

    /** Opens the edit form of a task. */
    public static void openEditor(Activity activity, Task task) {
        activity.startActivity(new Intent(activity, TaskFormActivity.class)
                .putExtra(TaskFormActivity.EXTRA_TASK_ID, task.getId()));
    }
}
