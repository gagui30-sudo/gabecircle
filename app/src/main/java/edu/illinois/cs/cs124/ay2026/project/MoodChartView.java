package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Custom view that draws a smooth line chart of the user's recent mood scores.
 *
 * <p>Shows up to the last 7 check-ins with:
 * <ul>
 *   <li>A gradient fill under the curve
 *   <li>A smooth Bezier line (Catmull-Rom tangents)
 *   <li>Y-axis labels ("1", "5", "10") on the left
 *   <li>Date labels along the bottom
 *   <li>A score callout above the most recent dot
 * </ul>
 */
public class MoodChartView extends View {

    private final List<Float> scores = new ArrayList<>();
    private final List<String> dates = new ArrayList<>();

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dateLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scoreLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint fillPaint; // rebuilt in onDraw once height is known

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
        float d = getResources().getDisplayMetrics().density;

        linePaint.setColor(0xFF7C3AED);
        linePaint.setStrokeWidth(2.5f * d);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        dotPaint.setColor(0xFF7C3AED);
        dotPaint.setStyle(Paint.Style.FILL);

        dotBorderPaint.setColor(0xFFFFFFFF);
        dotBorderPaint.setStyle(Paint.Style.FILL);

        dateLabelPaint.setColor(0xFF9CA3AF);
        dateLabelPaint.setTextSize(10f * d);
        dateLabelPaint.setTextAlign(Paint.Align.CENTER);

        yLabelPaint.setColor(0xFFB0B7C3);
        yLabelPaint.setTextSize(9f * d);
        yLabelPaint.setTextAlign(Paint.Align.RIGHT);

        scoreLabelPaint.setColor(0xFF7C3AED);
        scoreLabelPaint.setTextSize(10f * d);
        scoreLabelPaint.setTextAlign(Paint.Align.CENTER);
        scoreLabelPaint.setTypeface(Typeface.DEFAULT_BOLD);

        gridPaint.setColor(0x14000000);
        gridPaint.setStrokeWidth(1f);
        gridPaint.setStyle(Paint.Style.STROKE);

        emptyPaint.setColor(0xFF9CA3AF);
        emptyPaint.setTextSize(13f * d);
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
                    scores.isEmpty() ? "No check-ins yet" : "Add one more check-in to see your trend",
                    getWidth() / 2f, getHeight() / 2f, emptyPaint);
            return;
        }

        float d = getResources().getDisplayMetrics().density;

        // Padding: extra left for Y-axis labels, bottom for date labels.
        float padL    = 36f * d;
        float padR    = 16f * d;
        float padTop  = 18f * d; // room for score callout on the latest dot
        float padBot  = 28f * d; // room for date labels

        float chartW = getWidth() - padL - padR;
        float chartH = getHeight() - padTop - padBot;
        int n = scores.size();
        float stepX = chartW / (n - 1);

        // Rebuild gradient fill paint now that we have real height.
        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(new LinearGradient(
                0, padTop, 0, padTop + chartH,
                0x357C3AED, 0x007C3AED, Shader.TileMode.CLAMP));

        // ── Y-axis grid lines and labels ───────────────────────────────────

        int[] yTicks = {1, 5, 10};
        for (int tick : yTicks) {
            float y = yFor(tick, padTop, chartH);
            // Grid line across chart area
            canvas.drawLine(padL, y, padL + chartW, y, gridPaint);
            // Label to the left of the chart
            canvas.drawText(String.valueOf(tick), padL - 5f * d, y + 3.5f * d, yLabelPaint);
        }

        // ── Precompute all (x, y) positions ───────────────────────────────

        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = padL + i * stepX;
            ys[i] = yFor(scores.get(i), padTop, chartH);
        }

        // ── Catmull-Rom tangents for smooth Bezier curve ──────────────────

        float[] tx = new float[n];
        float[] ty = new float[n];
        for (int i = 0; i < n; i++) {
            if (i == 0) {
                tx[i] = xs[1] - xs[0];
                ty[i] = ys[1] - ys[0];
            } else if (i == n - 1) {
                tx[i] = xs[n - 1] - xs[n - 2];
                ty[i] = ys[n - 1] - ys[n - 2];
            } else {
                tx[i] = (xs[i + 1] - xs[i - 1]) / 2f;
                ty[i] = (ys[i + 1] - ys[i - 1]) / 2f;
            }
        }

        // ── Build line and fill paths ─────────────────────────────────────

        Path linePath = new Path();
        Path fillPath = new Path();

        linePath.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], padTop + chartH);
        fillPath.lineTo(xs[0], ys[0]);

        for (int i = 0; i < n - 1; i++) {
            float cp1x = xs[i]     + tx[i]     / 3f;
            float cp1y = ys[i]     + ty[i]     / 3f;
            float cp2x = xs[i + 1] - tx[i + 1] / 3f;
            float cp2y = ys[i + 1] - ty[i + 1] / 3f;
            linePath.cubicTo(cp1x, cp1y, cp2x, cp2y, xs[i + 1], ys[i + 1]);
            fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, xs[i + 1], ys[i + 1]);
        }
        fillPath.lineTo(xs[n - 1], padTop + chartH);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);

        // ── Dots, date labels, and latest-score callout ───────────────────

        float dotOuter = 5f * d;
        float dotInner = 3f * d;
        for (int i = 0; i < n; i++) {
            canvas.drawCircle(xs[i], ys[i], dotOuter, dotBorderPaint);
            canvas.drawCircle(xs[i], ys[i], dotInner, dotPaint);
            canvas.drawText(dates.get(i), xs[i], getHeight() - 5f * d, dateLabelPaint);
        }

        // Score callout above the most recent (rightmost) dot.
        int score = Math.round(scores.get(n - 1));
        canvas.drawText(String.valueOf(score), xs[n - 1], ys[n - 1] - 9f * d, scoreLabelPaint);
    }

    /** Maps a mood score (1–10) to a canvas Y coordinate. */
    private float yFor(float score, float padTop, float chartH) {
        return padTop + chartH * (1f - (score - 1f) / 9f);
    }
}
