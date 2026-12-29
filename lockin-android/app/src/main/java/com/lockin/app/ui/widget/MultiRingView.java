package com.lockin.app.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.lockin.app.R;

import java.util.ArrayList;
import java.util.List;

/** Concentric rings, one per subject (Home "weekly progress"). */
public class MultiRingView extends View {

    /** One ring: its colour and progress between 0 and 1. */
    public static class Ring {
        final int color;
        final float progress;

        public Ring(int color, float progress) {
            this.color = color;
            this.progress = progress;
        }
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final float stroke;
    private final float gap;
    private final List<Ring> rings = new ArrayList<>();

    public MultiRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        stroke = getResources().getDimension(R.dimen.ring_stroke_small);
        gap = stroke * 0.6f;
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(context.getColor(R.color.ring_track));
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setRings(List<Ring> values) {
        rings.clear();
        rings.addAll(values);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        if (rings.isEmpty()) {
            float radius = size / 2f - stroke / 2f;   // nothing to show yet: one empty track
            bounds.set(cx - radius, cy - radius, cx + radius, cy + radius);
            canvas.drawOval(bounds, trackPaint);
            return;
        }
        for (int i = 0; i < rings.size(); i++) {
            float radius = size / 2f - stroke / 2f - i * (stroke + gap);
            if (radius <= stroke) {
                break;
            }
            bounds.set(cx - radius, cy - radius, cx + radius, cy + radius);
            canvas.drawOval(bounds, trackPaint);
            Ring ring = rings.get(i);
            if (ring.progress > 0f) {
                arcPaint.setColor(ring.color);
                canvas.drawArc(bounds, -90, Math.min(1f, ring.progress) * 360f, false, arcPaint);
            }
        }
    }
}
