package dev.luna.power.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.wifi.WifiManager;
import android.view.View;

public class BubbleView extends View {
    private static final float[][] ARCS = {{8.5f, 16.429f, 5}, {5, 12.859f, 10}, {2, 8.82f, 15}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final WifiManager wifi;
    private int level = -1;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            int rssi = wifi.getConnectionInfo().getRssi();
            int next = rssi <= -127 ? -1 : WifiManager.calculateSignalLevel(rssi, ARCS.length + 1);
            if (next != level) {
                level = next;
                invalidate();
            }
            postDelayed(this, 2000);
        }
    };

    public BubbleView(Context context) {
        super(context);
        wifi = context.getApplicationContext().getSystemService(WifiManager.class);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float center = getWidth() / 2f;
        float radius = center - Glass.dp(getContext(), 2);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Glass.PANEL);
        canvas.drawCircle(center, center, radius, paint);
        stroke(Glass.EDGE, Glass.dp(getContext(), 1));
        canvas.drawCircle(center, center, radius, paint);

        float unit = radius / 18;
        canvas.translate(center - 12 * unit, center - 12.5f * unit);
        canvas.scale(unit, unit);
        stroke(tint(level >= 0), 2.2f);
        canvas.drawPoint(12, 20, paint);
        for (int index = 0; index < ARCS.length; index++) {
            float x = ARCS[index][0], y = ARCS[index][1], size = ARCS[index][2];
            float half = 12 - x;
            float middle = y + (float) Math.sqrt(size * size - half * half);
            float angle = (float) Math.toDegrees(Math.asin(half / size));
            paint.setColor(tint(index < level));
            canvas.drawArc(12 - size, middle - size, 12 + size, middle + size, 270 - angle, 2 * angle, false, paint);
        }
    }

    private int tint(boolean lit) {
        return lit ? Color.WHITE : 0x40FFFFFF;
    }

    private void stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(width);
    }
}
