package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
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
        float x = getWidth() / 2f, y = getHeight() * 0.48f, r = Math.min(x, y) * 0.9f;
        shown += (level - shown) * 0.08f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Style.dp(getContext(), 3));
        for (int tick = 0; tick <= 36; tick++) {
            boolean lit = tick <= shown * 36;
            paint.setColor(!lit ? 0x40FFFFFF : tick > 29 ? 0xFFFF5C8A : Style.TEAL);
            double angle = Math.toRadians(135 + tick * 7.5);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle), in = r * (tick % 6 == 0 ? 0.76f : 0.84f);
            canvas.drawLine(x + cos * in, y + sin * in, x + cos * r, y + sin * r, paint);
        }
        paint.setStrokeWidth(Style.dp(getContext(), 1));
        paint.setColor(Style.PURPLE);
        canvas.drawArc(x - r * 0.66f, y - r * 0.66f, x + r * 0.66f, y + r * 0.66f,
            SystemClock.uptimeMillis() % 6000 * 0.06f, 80, false, paint);

        text(canvas, value, x, y + r * 0.1f, r * 0.42f, Style.WHITE);
        text(canvas, unit, x, y + r * 0.36f, r * 0.17f, 0x99FFFFFF);
        text(canvas, name, x, y + r * 0.95f, r * 0.24f, Style.TEAL);
        postInvalidateOnAnimation();
    }

    private void text(Canvas canvas, String text, float x, float y, float size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size);
        canvas.drawText(text, x, y, paint);
    }
}
