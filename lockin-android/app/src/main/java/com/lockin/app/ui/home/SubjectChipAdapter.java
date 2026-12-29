package com.lockin.app.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import android.content.res.ColorStateList;

import com.lockin.app.R;
import com.lockin.app.data.model.Subject;
import com.lockin.app.util.ColorUtils;

import java.util.ArrayList;
import java.util.List;

/** Horizontal list: a "+" box followed by one chip per subject. */
public class SubjectChipAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onAddSubject();

        void onSubjectClick(Subject subject);

        void onSubjectLongClick(Subject subject);
    }

    private static final int TYPE_ADD = 0;
    private static final int TYPE_SUBJECT = 1;

    private final List<Subject> subjects = new ArrayList<>();
    private final Listener listener;

    public SubjectChipAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Subject> items) {
        subjects.clear();
        subjects.addAll(items);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? TYPE_ADD : TYPE_SUBJECT;
    }

    @Override
    public int getItemCount() {
        return subjects.size() + 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_ADD) {
            View view = inflater.inflate(R.layout.item_add_chip, parent, false);
            view.setOnClickListener(v -> listener.onAddSubject());
            return new RecyclerView.ViewHolder(view) { };
        }
        return new SubjectHolder(inflater.inflate(R.layout.item_subject_chip, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof SubjectHolder) {
            ((SubjectHolder) holder).bind(subjects.get(position - 1));
        }
    }

    class SubjectHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvName;

        SubjectHolder(View view) {
            super(view);
            ivIcon = view.findViewById(R.id.iv_icon);
            tvName = view.findViewById(R.id.tv_name);
        }

        void bind(Subject subject) {
            int color = ColorUtils.parse(subject.getColorHex(), itemView.getContext().getColor(R.color.accent_cyan));
            ImageViewCompat.setImageTintList(ivIcon, ColorStateList.valueOf(color));
            tvName.setText(subject.getName());
            itemView.setOnClickListener(v -> listener.onSubjectClick(subject));
            itemView.setOnLongClickListener(v -> {
                listener.onSubjectLongClick(subject);
                return true;
            });
        }
    }
}
