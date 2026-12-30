package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;

import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.anim.Loop;
import dev.luna.power.ui.theme.Style;

public class Gauge extends View {
    private static final int DANGER = 30;
    private static final long SPIN = 6000;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String name, unit;
    private final Loop motion;
    private float[] lines;
    private String value = "--";
    private float level, x, y, r;

    public Gauge(Context context, String name, String unit, Loop motion) {
        super(context);
        this.name = name;
        this.unit = unit;
        this.motion = motion;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
    }

    public void show(String value, float level) {
        level = Math.max(0, Math.min(level, 1));
        if (level == this.level && value.equals(this.value)) return;
        this.value = value;
        this.level = level;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        x = width / 2f;
        y = height * 0.48f;
        r = Math.min(x, y) * 0.9f;
        lines = Native.dial(x, y, r);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int ticks = lines.length / 4, lit = (int) (level * (ticks - 1)) + 1, safe = Math.min(lit, DANGER);

        Style.stroke(paint, Style.TEAL, Style.dp(getContext(), 3));
        ticks(canvas, 0, safe, Style.TEAL);
        ticks(canvas, safe, lit, 0xFFFF5C8A);
        ticks(canvas, lit, ticks, 0x40FFFFFF);

        Style.stroke(paint, 0x999FE8FF, Style.dp(getContext(), 1));
        canvas.drawArc(x - r * 0.66f, y - r * 0.66f, x + r * 0.66f, y + r * 0.66f, 300 + motion.at(SPIN) * 360, 80, false, paint);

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
