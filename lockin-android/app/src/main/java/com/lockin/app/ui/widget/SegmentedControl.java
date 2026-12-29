package com.lockin.app.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.lockin.app.R;

/**
 * Gradient pill with one dark "selected" segment, like the mock-up
 * (Focus / Short break / Long break, Day / Week / Month).
 */
public class SegmentedControl extends LinearLayout {

    public interface OnSegmentSelectedListener {
        void onSegmentSelected(int index);
    }

    private OnSegmentSelectedListener listener;
    private int selected;

    public SegmentedControl(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(HORIZONTAL);
        setBackgroundResource(R.drawable.bg_segment);
        int inset = getResources().getDimensionPixelSize(R.dimen.spacing_xs);
        setPadding(inset, inset, inset, inset);
    }

    public void setOptions(String... options) {
        removeAllViews();
        for (int i = 0; i < options.length; i++) {
            TextView item = new TextView(getContext());
            item.setText(options[i]);
            item.setGravity(Gravity.CENTER);
            item.setMaxLines(1);
            item.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_small) * 1.15f);
            final int index = i;
            item.setOnClickListener(v -> select(index, true));
            addView(item, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f));
        }
        select(Math.min(selected, options.length - 1), false);
    }

    public void setOnSegmentSelectedListener(OnSegmentSelectedListener listener) {
        this.listener = listener;
    }

    public int getSelectedIndex() {
        return selected;
    }

    /** Selects a segment without calling the listener. */
    public void setSelectedIndex(int index) {
        select(index, false);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).setEnabled(enabled);
        }
        setAlpha(enabled ? 1f : 0.6f);
    }

    private void select(int index, boolean fromUser) {
        if (index < 0) {
            return;
        }
        boolean changed = index != selected;
        selected = index;
        for (int i = 0; i < getChildCount(); i++) {
            TextView item = (TextView) getChildAt(i);
            boolean isSelected = i == index;
            item.setSelected(isSelected);
            item.setBackgroundResource(isSelected ? R.drawable.bg_segment_selected : 0);
            item.setTextColor(getContext().getColor(isSelected ? R.color.text_primary : R.color.text_on_accent));
        }
        if (fromUser && changed && listener != null) {
            listener.onSegmentSelected(index);
        }
    }
}
