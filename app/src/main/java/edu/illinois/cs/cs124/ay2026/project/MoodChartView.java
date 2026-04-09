package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Custom view that draws a line chart of the user's recent mood scores.
 * Shows up to the last 7 check-ins with a gradient fill, line, dots, and date labels.
 */
public class MoodChartView extends View {

    private final List<Float> scores = new ArrayList<>();
    private final List<String> dates = new ArrayList<>();

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint fillPaint;

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("M/d", Locale.getDefault());

    public MoodChartView(Context context) {
        super(context);
        init();
    }

    public MoodChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        linePaint.setColor(0xFF7C3AED); // primary purple
        linePaint.setStrokeWidth(2.5f * density);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        dotPaint.setColor(0xFF7C3AED);
        dotPaint.setStyle(Paint.Style.FILL);

        dotBorderPaint.setColor(0xFFFFFFFF);
        dotBorderPaint.setStyle(Paint.Style.FILL);

        labelPaint.setColor(0xFF6B7280);
        labelPaint.setTextSize(10f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setColor(0x18000000);
        gridPaint.setStrokeWidth(1f);
        gridPaint.setStyle(Paint.Style.STROKE);

        emptyPaint.setColor(0xFF9CA3AF);
        emptyPaint.setTextSize(13f * density);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    /** Feed in check-ins sorted oldest → newest; the view takes the last 7. */
    public void setData(List<CheckIn> checkIns) {
        scores.clear();
        dates.clear();
        if (checkIns == null || checkIns.isEmpty()) {
            invalidate();
            return;
        }
        int start = Math.max(0, checkIns.size() - 7);
        for (int i = start; i < checkIns.size(); i++) {
            scores.add((float) checkIns.get(i).getMoodScore());
            dates.add(DATE_FORMAT.format(new Date(checkIns.get(i).getTimestamp())));
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (scores.size() < 2) {
            canvas.drawText(
                    scores.isEmpty() ? "No check-ins yet" : "Need at least 2 check-ins",
                    getWidth() / 2f, getHeight() / 2f, emptyPaint);
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float padL = 16f * density;
        float padR = 16f * density;
        float padTop = 16f * density;
        float padBottom = 28f * density; // space for date labels

        float chartW = getWidth() - padL - padR;
        float chartH = getHeight() - padTop - padBottom;
        float stepX = chartW / (scores.size() - 1);

        // Rebuild fill paint here so we have real height from onDraw.
        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(new LinearGradient(
                0, padTop, 0, padTop + chartH,
                0x407C3AED, 0x007C3AED, Shader.TileMode.CLAMP));

        // Subtle horizontal grid lines at 2, 4, 6, 8, 10.
        for (int score = 2; score <= 10; score += 2) {
            float y = yFor(score, padTop, chartH);
            canvas.drawLine(padL, y, padL + chartW, y, gridPaint);
        }

        // Build line and fill paths.
        Path linePath = new Path();
        Path fillPath = new Path();

        for (int i = 0; i < scores.size(); i++) {
            float x = padL + i * stepX;
            float y = yFor(scores.get(i), padTop, chartH);
            if (i == 0) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, padTop + chartH);
                fillPath.lineTo(x, y);
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
        }
        fillPath.lineTo(padL + (scores.size() - 1) * stepX, padTop + chartH);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);

        // Dots and date labels.
        float dotOuter = 5f * density;
        float dotInner = 3f * density;
        for (int i = 0; i < scores.size(); i++) {
            float x = padL + i * stepX;
            float y = yFor(scores.get(i), padTop, chartH);
            canvas.drawCircle(x, y, dotOuter, dotBorderPaint);
            canvas.drawCircle(x, y, dotInner, dotPaint);
            canvas.drawText(dates.get(i), x, getHeight() - 6f * density, labelPaint);
        }
    }

    /** Maps a mood score (1–10) to a canvas Y coordinate. */
    private float yFor(float score, float padTop, float chartH) {
        return padTop + chartH * (1f - (score - 1f) / 9f);
    }
}
