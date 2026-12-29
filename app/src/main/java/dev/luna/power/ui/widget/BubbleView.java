package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.view.View;

import dev.luna.power.core.loop.Loop;
import dev.luna.power.ui.theme.Style;

public class BubbleView extends View {
    private static final float[][] ARCS = {{8.5f, 16.429f, 5}, {5, 12.859f, 10}, {2, 8.82f, 15}};
    private static final long PERIOD = 2400, RATE = 50;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF[] ovals = new RectF[ARCS.length];
    private final float[] sweeps = new float[ARCS.length];
    private final float center, radius, line;
    private final Shader body, rim;
    private final Runnable frame = this::advance;
    private long elapsed, last;
    private boolean playing;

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
        playing = on;
        if (on) start();
        else Loop.stop(frame);
    }

    public void press(boolean down) {
        Style.spring(this, down ? 0.86f : 1, 220);
    }

    private void start() {
        last = SystemClock.uptimeMillis();
        Loop.every(RATE, frame);
    }

    private void advance() {
        long now = SystemClock.uptimeMillis();
        elapsed = (elapsed + now - last) % PERIOD;
        last = now;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (playing) start();
    }

    @Override
    protected void onDetachedFromWindow() {
        Loop.stop(frame);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float time = elapsed / (float) PERIOD;
        float breath = (float) Math.sin(time * 2 * Math.PI);

        for (int ring = 0; ring < 2; ring++) {
            float wave = (time + ring * 0.5f) % 1;
            Style.stroke(paint, Color.argb((int) (120 * (1 - wave)), 160, 140, 255), line);
            canvas.drawCircle(center, center, radius + (center - radius - line) * wave, paint);
        }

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

        drawWifi(canvas, time);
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
            paint.setAlpha((int) (140 + 115 * glow));
            canvas.drawArc(ovals[index], 270 - sweeps[index], 2 * sweeps[index], false, paint);
        }
        canvas.restore();
    }
}
