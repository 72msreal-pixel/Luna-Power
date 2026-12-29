package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

import dev.luna.power.ui.theme.Style;

public class Gauge extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String name, unit;
    private String value = "--";
    private float level, shown;

    public Gauge(Context context, String name, String unit) {
        super(context);
        this.name = name;
        this.unit = unit;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
    }

    public void show(String value, float level) {
        this.value = value;
        this.level = level;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float x = getWidth() / 2f, h = getHeight(), r = Math.min(x * 0.9f, h * 0.32f), y = h * 0.45f;
        shown += (level - shown) * 0.08f;

        text(canvas, value, x, h * 0.17f, h * 0.17f, Style.WHITE);
        text(canvas, unit, x, h * 0.23f, h * 0.055f, 0x99FFFFFF);

        paint.setStyle(Paint.Style.FILL);
        for (int layer = 3; layer >= 0; layer--) {
            paint.setColor(layer == 0 ? 0xFF241F45 : 0x408F7BFF);
            oval(canvas, x, y + layer * h * 0.022f, r * (1 - (3 - layer) * 0.08f));
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Style.dp(getContext(), 3));
        paint.setColor(Style.TEAL);
        paint.setPathEffect(new DashPathEffect(new float[]{r / 5, r / 8}, -SystemClock.uptimeMillis() % 100000 / 25f));
        oval(canvas, x, y, r);
        paint.setPathEffect(null);
        paint.setColor(Style.PURPLE);
        paint.setStrokeWidth(Style.dp(getContext(), 5));
        canvas.drawArc(x - r * 0.65f, y - r * 0.23f, x + r * 0.65f, y + r * 0.23f, -90, 360 * shown, false, paint);

        text(canvas, "— " + name + " —", x, h * 0.67f, h * 0.075f, Style.TEAL);

        paint.setStrokeWidth(Style.dp(getContext(), 2));
        for (int line = 0; line < 10; line++) {
            float top = h * (0.72f + 0.028f * line), half = r * (0.9f - 0.05f * line);
            paint.setColor((9 - line) < shown * 10 ? Style.TEAL : 0x33FFFFFF);
            canvas.drawLine(x - half, top, x + half, top, paint);
        }
        postInvalidateOnAnimation();
    }

    private void oval(Canvas canvas, float x, float y, float radius) {
        canvas.drawOval(x - radius, y - radius * 0.36f, x + radius, y + radius * 0.36f, paint);
    }

    private void text(Canvas canvas, String text, float x, float y, float size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size);
        canvas.drawText(text, x, y, paint);
    }
}
