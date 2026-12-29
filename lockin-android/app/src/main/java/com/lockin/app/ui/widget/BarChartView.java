package com.lockin.app.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.lockin.app.R;

import java.util.ArrayList;
import java.util.List;

/** Bar chart of focus minutes (Statistics "Breakdown"): rounded gradient bars, dashed grid. */
public class BarChartView extends View {

    private static final int GRID_STEPS = 5;
    private static final int MIN_SCALE_MINUTES = 60;
    private static final int SCALE_ROUNDING = 30;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float labelGap;
    private final List<String> labels = new ArrayList<>();
    private final List<Integer> values = new ArrayList<>();

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        labelGap = getResources().getDimension(R.dimen.spacing_s);

        gridPaint.setColor(context.getColor(R.color.divider));
        gridPaint.setStrokeWidth(getResources().getDisplayMetrics().density);
        gridPaint.setPathEffect(new DashPathEffect(new float[]{12f, 10f}, 0f));

        textPaint.setColor(context.getColor(R.color.text_secondary));
        textPaint.setTextSize(getResources().getDimension(R.dimen.text_small));

        barPaint.setStyle(Paint.Style.STROKE);
        barPaint.setStrokeCap(Paint.Cap.ROUND);
        barPaint.setStrokeWidth(getResources().getDimension(R.dimen.chart_bar_width));
    }

    /** @param barLabels x-axis labels, @param minutes one value per label */
    public void setData(List<String> barLabels, List<Integer> minutes) {
        labels.clear();
        labels.addAll(barLabels);
        values.clear();
        values.addAll(minutes);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) {
            return;
        }
        int scale = scaleMinutes();

        // Left column: y-axis labels
        float axisWidth = textPaint.measureText(axisLabel(scale)) + labelGap;
        float textHeight = textPaint.getTextSize();
        float chartTop = getPaddingTop() + textHeight / 2f;
        float chartBottom = getHeight() - getPaddingBottom() - textHeight - labelGap * 1.5f;
        float chartLeft = getPaddingLeft() + axisWidth;
        float chartRight = getWidth() - getPaddingRight();

        for (int i = 0; i <= GRID_STEPS; i++) {
            float y = chartBottom - (chartBottom - chartTop) * i / GRID_STEPS;
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint);
            canvas.drawText(axisLabel(scale * i / GRID_STEPS), getPaddingLeft(), y + textHeight / 3f, textPaint);
        }

        // Bars and x-axis labels
        float slot = (chartRight - chartLeft) / values.size();
        barPaint.setShader(new LinearGradient(0, chartTop, 0, chartBottom,
                getContext().getColor(R.color.accent_cyan), getContext().getColor(R.color.accent_blue),
                Shader.TileMode.CLAMP));
        float capInset = barPaint.getStrokeWidth() / 2f;
        for (int i = 0; i < values.size(); i++) {
            float x = chartLeft + slot * i + slot / 2f;
            int minutes = values.get(i);
            if (minutes > 0) {
                float top = chartBottom - (chartBottom - chartTop) * minutes / scale;
                canvas.drawLine(x, chartBottom - capInset, x, Math.min(top + capInset, chartBottom - capInset), barPaint);
            }
            String label = i < labels.size() ? labels.get(i) : "";
            canvas.drawText(label, x - textPaint.measureText(label) / 2f, getHeight() - getPaddingBottom(), textPaint);
        }
    }

    /** Top of the y axis: at least 1 h, rounded up to the next 30 min. */
    private int scaleMinutes() {
        int max = 0;
        for (int v : values) {
            max = Math.max(max, v);
        }
        int rounded = (max + SCALE_ROUNDING - 1) / SCALE_ROUNDING * SCALE_ROUNDING;
        return Math.max(MIN_SCALE_MINUTES, rounded);
    }

    private String axisLabel(int minutes) {
        return getContext().getString(R.string.duration_hours_minutes, minutes / 60, minutes % 60);
    }
}
