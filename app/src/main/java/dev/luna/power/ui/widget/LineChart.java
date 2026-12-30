package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.theme.Style;

public class LineChart extends View {
    private static final int HEAD = 3;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float unit;
    private float[] trace;

    public LineChart(Context context) {
        super(context);
        unit = Style.dp(context, 1);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setBackground(Style.glass(context, false));
    }

    public void update() {
        trace = Native.trace();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (trace == null) return;
        float left = unit * 30, right = getWidth() - unit * 10, top = unit * 26, bottom = getHeight() - unit * 10;
        float total = trace[0], low = trace[1], high = trace[2];
        int count = trace.length - HEAD;

        Style.fill(paint, Style.WHITE);
        paint.setTextSize(unit * 11);
        canvas.drawText(String.format("RAM %.2f / %.1f GB", trace[trace.length - 1], total), unit * 10, unit * 16, paint);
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
        for (int index = 0; index < count; index++) {
            x = left + (right - left) * index / Math.max(1, count - 1);
            y = bottom - (bottom - top) * (trace[HEAD + index] - low) / (high - low);
            if (index == 0) path.moveTo(x, y);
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
