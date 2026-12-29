package dev.luna.power.ui.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;

import dev.luna.power.ui.theme.Style;

public class BubbleView extends View {
    private static final float[][] ARCS = {{8.5f, 16.429f, 5}, {5, 12.859f, 10}, {2, 8.82f, 15}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);
    private final float center, radius;
    private final Shader body, rim;

    public BubbleView(Context context) {
        super(context);
        center = Style.dp(context, 36);
        radius = Style.dp(context, 25);
        body = new LinearGradient(center - radius, center - radius, center + radius, center + radius,
            0xE68F7BFF, 0xCC1B8FB5, Shader.TileMode.CLAMP);
        rim = new SweepGradient(center, center,
            new int[]{0x22FFFFFF, 0xFFFFFFFF, 0x22FFFFFF, 0xAA9FE8FF, 0x22FFFFFF}, null);
        paint.setStrokeCap(Paint.Cap.ROUND);
        clock.setDuration(2400);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(animator -> invalidate());
    }

    public void press(boolean down) {
        float scale = down ? 0.86f : 1;
        animate().scaleX(scale).scaleY(scale).setDuration(220).setInterpolator(new OvershootInterpolator(3));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        clock.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        clock.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float time = (float) clock.getAnimatedValue();
        float breath = (float) Math.sin(time * 2 * Math.PI);

        for (int ring = 0; ring < 2; ring++) {
            float wave = (time + ring * 0.5f) % 1;
            stroke(Color.argb((int) (120 * (1 - wave)), 160, 140, 255), Style.dp(getContext(), 2));
            canvas.drawCircle(center, center, radius + (center - radius - paint.getStrokeWidth()) * wave, paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setShader(body);
        canvas.drawCircle(center, center, radius, paint);
        paint.setShader(null);
        paint.setColor(Color.argb((int) (55 + 20 * breath), 255, 255, 255));
        canvas.drawOval(center - radius * 0.65f, center - radius * 0.88f,
            center + radius * 0.65f, center - radius * 0.15f, paint);

        stroke(Color.WHITE, Style.dp(getContext(), 2));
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
        stroke(Color.WHITE, 2.2f);
        canvas.drawPoint(12, 20, paint);
        for (int index = 0; index < ARCS.length; index++) {
            float x = ARCS[index][0], y = ARCS[index][1], size = ARCS[index][2];
            float half = 12 - x;
            float middle = y + (float) Math.sqrt(size * size - half * half);
            float angle = (float) Math.toDegrees(Math.asin(half / size));
            float glow = Math.max(0, 1 - Math.abs(time * 5 - index - 1));
            paint.setAlpha((int) (140 + 115 * glow));
            canvas.drawArc(12 - size, middle - size, 12 + size, middle + size, 270 - angle, 2 * angle, false, paint);
        }
        canvas.restore();
    }

    private void stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(width);
    }
}
