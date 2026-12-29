package com.lockin.app.ui.tasks;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lockin.app.R;
import com.lockin.app.data.model.Task;
import com.lockin.app.util.ColorUtils;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Labels;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Task cards: subject icon, title, subject chip, "x/y completed", round check button. */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.Holder> {

    public interface Listener {
        void onTaskClick(Task task);

        void onToggleDone(Task task);
    }

    private final List<Task> tasks = new ArrayList<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Task> items) {
        tasks.clear();
        tasks.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final View iconBox;
        private final View priorityDot;
        private final TextView tvTitle;
        private final TextView tvSubject;
        private final TextView tvMeta;
        private final ImageButton btnCheck;

        Holder(View view) {
            super(view);
            iconBox = view.findViewById(R.id.icon_box);
            priorityDot = view.findViewById(R.id.priority_dot);
            tvTitle = view.findViewById(R.id.tv_title);
            tvSubject = view.findViewById(R.id.tv_subject);
            tvMeta = view.findViewById(R.id.tv_meta);
            btnCheck = view.findViewById(R.id.btn_check);
        }

        void bind(Task task) {
            Context context = itemView.getContext();
            int subjectColor = ColorUtils.parse(task.getSubjectColor(), context.getColor(R.color.accent_indigo));

            iconBox.setBackgroundTintList(ColorStateList.valueOf(subjectColor));
            priorityDot.setBackgroundTintList(ColorStateList.valueOf(Labels.priorityColor(context, task.getPriority())));
            priorityDot.setContentDescription(Labels.priority(context, task.getPriority()));
            tvTitle.setText(task.getTitle());
            tvTitle.setAlpha(task.isDone() ? 0.5f : 1f);

            if (task.getSubjectName() != null) {
                tvSubject.setVisibility(View.VISIBLE);
                tvSubject.setText(task.getSubjectName());
                tvSubject.setTextColor(subjectColor);
            } else {
                tvSubject.setVisibility(View.GONE);
            }

            String meta = context.getString(R.string.task_progress,
                    task.getCompletedPomodoros(), task.getEstimatedPomodoros());
            LocalDate due = DateUtils.parseDate(task.getDueDate());
            if (due != null) {
                meta += " · " + DateUtils.formatDate(due);
            }
            tvMeta.setText(meta);

            btnCheck.setActivated(task.isDone());
            btnCheck.setImageAlpha(task.isDone() ? 255 : 0);
            btnCheck.setOnClickListener(v -> listener.onToggleDone(task));
            itemView.setOnClickListener(v -> listener.onTaskClick(task));
        }
    }
}
