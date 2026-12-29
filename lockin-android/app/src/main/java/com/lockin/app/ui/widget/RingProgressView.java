package com.lockin.app.ui.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.lockin.app.R;

/** Circular progress with a cyan → blue gradient arc (Focus timer, Rounds card). */
public class RingProgressView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final Matrix rotation = new Matrix();
    private final int startColor;
    private final int endColor;
    private float progress;

    public RingProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.RingProgressView);
        float stroke = a.getDimension(R.styleable.RingProgressView_ringStrokeWidth,
                getResources().getDimension(R.dimen.ring_stroke_small));
        int trackColor = a.getColor(R.styleable.RingProgressView_ringTrackColor, context.getColor(R.color.ring_track));
        startColor = a.getColor(R.styleable.RingProgressView_ringStartColor, context.getColor(R.color.accent_cyan));
        endColor = a.getColor(R.styleable.RingProgressView_ringEndColor, context.getColor(R.color.accent_blue));
        a.recycle();

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(trackColor);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    /** @param value between 0 and 1 */
    public void setProgress(float value) {
        progress = Math.max(0f, Math.min(1f, value));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float half = trackPaint.getStrokeWidth() / 2f;
        float size = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                getHeight() - getPaddingTop() - getPaddingBottom());
        float left = getPaddingLeft() + (getWidth() - getPaddingLeft() - getPaddingRight() - size) / 2f;
        float top = getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom() - size) / 2f;
        bounds.set(left + half, top + half, left + size - half, top + size - half);

        canvas.drawOval(bounds, trackPaint);
        if (progress <= 0f) {
            return;
        }
        SweepGradient gradient = new SweepGradient(bounds.centerX(), bounds.centerY(),
                new int[]{startColor, endColor}, new float[]{0f, Math.max(progress, 0.01f)});
        rotation.setRotate(-90, bounds.centerX(), bounds.centerY());
        gradient.setLocalMatrix(rotation);
        arcPaint.setShader(gradient);
        canvas.drawArc(bounds, -90, progress * 360f, false, arcPaint);
    }
}
