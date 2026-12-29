package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.theme.Style;

public class LineChart extends View {
    private static final float GB_PER_KB = 1024 / 1e9f;
    // static: the graph survives the panel being rebuilt on rotation
    private static final float[] history = new float[60];
    private static int count;
    private static float total;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float unit;

    public LineChart(Context context) {
        super(context);
        unit = Style.dp(context, 1);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setBackground(Style.glass(context, false));
    }

    public void update() {
        long ram = Native.ram();
        total = Native.max(ram) * GB_PER_KB;
        System.arraycopy(history, 1, history, 0, history.length - 1);
        history[history.length - 1] = Native.now(ram) * GB_PER_KB;
        count = Math.min(count + 1, history.length);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (count == 0) return;
        float left = unit * 30, right = getWidth() - unit * 10, top = unit * 26, bottom = getHeight() - unit * 10;
        float low = Float.MAX_VALUE, high = 0;
        int first = history.length - count;
        for (int index = first; index < history.length; index++) {
            low = Math.min(low, history[index]);
            high = Math.max(high, history[index]);
        }
        float middle = (low + high) / 2, half = Math.max((high - low) * 0.6f, 0.05f);
        low = middle - half;
        high = middle + half;

        Style.fill(paint, Style.WHITE);
        paint.setTextSize(unit * 11);
        canvas.drawText(String.format("RAM %.2f / %.1f GB", history[history.length - 1], total), unit * 10, unit * 16, paint);
        paint.setTextSize(unit * 8);
        for (int step = 0; step <= 2; step++) {
            float y = bottom - (bottom - top) * step / 2;
            Style.fill(paint, 0x80FFFFFF);
            canvas.drawText(String.format("%.2f", low + (high - low) * step / 2), unit * 6, y + unit * 3, paint);
            Style.stroke(paint, 0x22FFFFFF, unit);
            canvas.drawLine(left, y, right, y, paint);
        }

        path.rewind();
        float x = right, y = bottom;
        for (int index = first; index < history.length; index++) {
            x = left + (right - left) * (index - first) / Math.max(1, count - 1);
            y = bottom - (bottom - top) * (history[index] - low) / (high - low);
            if (index == first) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        Style.stroke(paint, 0x409FE8FF, unit * 5);
        canvas.drawPath(path, paint);
        Style.stroke(paint, Style.TEAL, unit * 1.5f);
        canvas.drawPath(path, paint);
        Style.fill(paint, Style.TEAL);
        canvas.drawCircle(x, y, unit * 3, paint);
    }
}
