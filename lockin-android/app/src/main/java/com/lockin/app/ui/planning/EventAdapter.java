package com.lockin.app.ui.planning;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.text.BidiFormatter;
import androidx.core.text.TextDirectionHeuristicsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.lockin.app.R;
import com.lockin.app.data.model.PlanningEvent;
import com.lockin.app.util.ColorUtils;
import com.lockin.app.util.DateUtils;
import com.lockin.app.util.Labels;

import java.util.ArrayList;
import java.util.List;

/** Events of the selected day: time, title, type, subject and place. */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.Holder> {

    public interface Listener {
        void onEventClick(PlanningEvent event);
    }

    private final List<PlanningEvent> events = new ArrayList<>();
    private final Listener listener;

    public EventAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<PlanningEvent> items) {
        events.clear();
        events.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(events.get(position));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final View typeBar;
        private final TextView tvTime;
        private final TextView tvTitle;
        private final TextView tvType;
        private final TextView tvSubject;
        private final TextView tvLocation;

        Holder(View view) {
            super(view);
            typeBar = view.findViewById(R.id.type_bar);
            tvTime = view.findViewById(R.id.tv_time);
            tvTitle = view.findViewById(R.id.tv_title);
            tvType = view.findViewById(R.id.tv_type);
            tvSubject = view.findViewById(R.id.tv_subject);
            tvLocation = view.findViewById(R.id.tv_location);
        }

        void bind(PlanningEvent event) {
            Context context = itemView.getContext();
            int typeColor = Labels.eventTypeColor(context, event.getType());

            typeBar.setBackgroundTintList(ColorStateList.valueOf(typeColor));
            String range = context.getString(R.string.time_range,
                    DateUtils.formatTime(DateUtils.parseTime(event.getStartTime())),
                    DateUtils.formatTime(DateUtils.parseTime(event.getEndTime())));
            // Keep "08:00 – 10:00" in this order in Arabic (right-to-left) too.
            tvTime.setText(BidiFormatter.getInstance().unicodeWrap(range, TextDirectionHeuristicsCompat.LTR));
            tvTitle.setText(event.getTitle());
            tvType.setText(Labels.eventType(context, event.getType()));
            tvType.setTextColor(typeColor);

            tvSubject.setVisibility(event.getSubjectName() == null ? View.GONE : View.VISIBLE);
            tvSubject.setText(event.getSubjectName());
            tvSubject.setTextColor(ColorUtils.parse(event.getSubjectColor(), context.getColor(R.color.text_secondary)));

            boolean hasPlace = !TextUtils.isEmpty(event.getLocation());
            tvLocation.setVisibility(hasPlace ? View.VISIBLE : View.GONE);
            tvLocation.setText(event.getLocation());

            itemView.setOnClickListener(v -> listener.onEventClick(event));
        }
    }
}
