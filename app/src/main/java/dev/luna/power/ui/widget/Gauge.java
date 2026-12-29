package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;

import dev.luna.power.core.loop.Loop;
import dev.luna.power.ui.theme.Style;

public class Gauge extends LiveView {
    private static final int TICKS = 37, DANGER = 30;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] lines = new float[TICKS * 4];
    private final String name, unit;
    private String value = "--";
    private float level, shown, x, y, r;

    public Gauge(Context context, String name, String unit) {
        super(context);
        this.name = name;
        this.unit = unit;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
    }

    public void show(String value, float level) {
        this.value = value;
        this.level = Math.max(0, Math.min(level, 1));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        play(Loop.FRAME);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        x = width / 2f;
        y = height * 0.48f;
        r = Math.min(x, y) * 0.9f;
        for (int tick = 0; tick < TICKS; tick++) {
            double angle = Math.toRadians(135 + tick * 7.5);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle), in = r * (tick % 6 == 0 ? 0.76f : 0.84f);
            lines[tick * 4] = x + cos * in;
            lines[tick * 4 + 1] = y + sin * in;
            lines[tick * 4 + 2] = x + cos * r;
            lines[tick * 4 + 3] = y + sin * r;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        shown += (level - shown) * 0.16f;
        int lit = (int) (shown * (TICKS - 1)) + 1, safe = Math.min(lit, DANGER);

        Style.stroke(paint, Style.TEAL, Style.dp(getContext(), 3));
        ticks(canvas, 0, safe, Style.TEAL);
        ticks(canvas, safe, lit, 0xFFFF5C8A);
        ticks(canvas, lit, TICKS, 0x40FFFFFF);

        Style.stroke(paint, 0x999FE8FF, Style.dp(getContext(), 1));
        canvas.drawArc(x - r * 0.66f, y - r * 0.66f, x + r * 0.66f, y + r * 0.66f,
            SystemClock.uptimeMillis() % 6000 * 0.06f, 80, false, paint);

        text(canvas, value, y + r * 0.1f, r * 0.42f, Style.WHITE);
        text(canvas, unit, y + r * 0.36f, r * 0.17f, 0x99FFFFFF);
        text(canvas, name, y + r * 0.95f, r * 0.24f, Style.TEAL);
    }

    private void ticks(Canvas canvas, int from, int to, int color) {
        paint.setColor(color);
        canvas.drawLines(lines, from * 4, (to - from) * 4, paint);
    }

    private void text(Canvas canvas, String text, float baseline, float size, int color) {
        Style.fill(paint, color);
        paint.setTextSize(size);
        canvas.drawText(text, x, baseline, paint);
    }
}
