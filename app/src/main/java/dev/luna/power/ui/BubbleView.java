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
    private final Runnable monitor = this::refresh;
    private int level;

    public BubbleView(Context context) {
        super(context);
        wifi = context.getApplicationContext().getSystemService(WifiManager.class);
        setBackground(Glass.shape(context, 28, Glass.CARD));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }

    @SuppressWarnings("deprecation")
    private void refresh() {
        int rssi = wifi.getConnectionInfo().getRssi();
        level = wifi.isWifiEnabled() && rssi > -127 ? 1 + WifiManager.calculateSignalLevel(rssi, 3) : 0;
        invalidate();
        postDelayed(monitor, 2000);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float unit = getWidth() * 0.55f / 24;
        canvas.translate(getWidth() / 2f - 12 * unit, getHeight() / 2f - 12.5f * unit);
        canvas.scale(unit, unit);

        paint.setStrokeWidth(2.2f);
        paint.setColor(shade(level > 0));
        canvas.drawPoint(12, 20, paint);
        for (int index = 0; index < ARCS.length; index++) {
            float x = ARCS[index][0], y = ARCS[index][1], size = ARCS[index][2];
            float half = 12 - x;
            float middle = y + (float) Math.sqrt(size * size - half * half);
            float angle = (float) Math.toDegrees(Math.asin(half / size));
            paint.setColor(shade(index < level));
            canvas.drawArc(12 - size, middle - size, 12 + size, middle + size, 270 - angle, 2 * angle, false, paint);
        }
    }

    private int shade(boolean lit) {
        return lit ? Color.WHITE : 0x45FFFFFF;
    }
}
