package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;

import dev.luna.power.ui.anim.Loop;
import dev.luna.power.ui.theme.Style;

public class BubbleView extends View {
    private static final float[][] ARCS = {{8.5f, 16.429f, 5}, {5, 12.859f, 10}, {2, 8.82f, 15}};
    private static final long PERIOD = 2400;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF[] ovals = new RectF[ARCS.length];
    private final float[] sweeps = new float[ARCS.length];
    private final float center, radius, line;
    private final Shader body, rim;
    private final Loop motion = new Loop(this::invalidate);

    public BubbleView(Context context) {
        super(context);
        center = Style.dp(context, 36);
        radius = Style.dp(context, 25);
        line = Style.dp(context, 2);
        body = new LinearGradient(center - radius, center - radius, center + radius, center + radius,
            Style.ACCENT[0], Style.ACCENT[1], Shader.TileMode.CLAMP);
        rim = new SweepGradient(center, center,
            new int[]{0x22FFFFFF, 0xFFFFFFFF, 0x22FFFFFF, 0xAA9FE8FF, 0x22FFFFFF}, null);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int index = 0; index < ARCS.length; index++) {
            float x = ARCS[index][0], y = ARCS[index][1], size = ARCS[index][2], half = 12 - x;
            float middle = y + (float) Math.sqrt(size * size - half * half);
            ovals[index] = new RectF(12 - size, middle - size, 12 + size, middle + size);
            sweeps[index] = (float) Math.toDegrees(Math.asin(half / size));
        }
    }

    public void play(boolean on) {
        motion.play(on);
        invalidate();
    }

    public void press(boolean down) {
        Style.spring(this, down ? 0.86f : 1, 220);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float time = motion.at(PERIOD);
        float breath = (float) Math.sin(time * 2 * Math.PI);

        for (int ring = 0; ring < 2; ring++) {
            float wave = (time + ring * 0.5f) % 1;
            Style.stroke(paint, Color.argb((int) (120 * (1 - wave)), 160, 140, 255), line);
            canvas.drawCircle(center, center, radius + (center - radius - line) * wave, paint);
        }

        drawTicks(canvas, time);

        // Opaque base, so the screen underneath does not muddy the details.
        Style.fill(paint, 0xFF140A1E);
        canvas.drawCircle(center, center, radius, paint);
        Style.fill(paint, Color.WHITE);
        paint.setShader(body);
        canvas.drawCircle(center, center, radius, paint);
        paint.setShader(null);
        paint.setColor(Color.argb((int) (55 + 20 * breath), 255, 255, 255));
        canvas.drawOval(center - radius * 0.65f, center - radius * 0.88f,
            center + radius * 0.65f, center - radius * 0.15f, paint);

        Style.stroke(paint, Color.WHITE, line);
        paint.setShader(rim);
        canvas.save();
        canvas.rotate(time * 360, center, center);
        canvas.drawCircle(center, center, radius, paint);
        canvas.restore();
        paint.setShader(null);

        float inner = radius * 0.76f;
        Style.stroke(paint, 0x99FFFFFF, line * 0.6f);
        for (int part = 0; part < 4; part++) {
            canvas.drawArc(center - inner, center - inner, center + inner, center + inner,
                part * 90 - time * 90, 55, false, paint);
        }

        drawWifi(canvas, time);
    }

    /** Gauge-style tick ring with two arcs orbiting outside it. */
    private void drawTicks(Canvas canvas, float time) {
        float unit = radius / 25;
        Style.stroke(paint, 0xCC9FE8FF, line * 0.8f);
        canvas.save();
        canvas.rotate(-time * 45, center, center);
        for (int tick = 0; tick < 32; tick++) {
            canvas.drawLine(center, center - radius - 6 * unit, center, center - radius - 3 * unit, paint);
            canvas.rotate(11.25f, center, center);
        }
        canvas.restore();

        float outer = radius + 9 * unit;
        Style.stroke(paint, 0xFF9FE8FF, line);
        for (int side = 0; side < 2; side++) {
            canvas.drawArc(center - outer, center - outer, center + outer, center + outer,
                time * 360 + side * 180, 70, false, paint);
        }
    }

    private void drawWifi(Canvas canvas, float time) {
        float unit = radius / 24;
        canvas.save();
        canvas.translate(center - 12 * unit, center - 12.5f * unit);
        canvas.scale(unit, unit);
        Style.stroke(paint, Color.WHITE, 2.2f);
        canvas.drawPoint(12, 20, paint);
        for (int index = 0; index < ARCS.length; index++) {
            float glow = Math.max(0, 1 - Math.abs(time * 5 - index - 1));
            paint.setAlpha((int) (205 + 50 * glow));
            canvas.drawArc(ovals[index], 270 - sweeps[index], 2 * sweeps[index], false, paint);
        }
        canvas.restore();
    }
}
