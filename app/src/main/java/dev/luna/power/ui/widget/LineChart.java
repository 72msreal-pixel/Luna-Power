package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import dev.luna.power.ui.theme.Style;

public class LineChart extends View {
    private final float[] values = new float[30];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float unit;
    private String title = "RAM --";
    private int count;

    public LineChart(Context context) {
        super(context);
        unit = Style.dp(context, 1);
    }

    public void push(float percent, String title) {
        System.arraycopy(values, 1, values, 0, values.length - 1);
        values[values.length - 1] = percent;
        count = Math.min(count + 1, values.length);
        this.title = title;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float left = unit * 30, right = getWidth() - unit * 10, top = unit * 26, bottom = getHeight() - unit * 10;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xF20E0F14);
        canvas.drawRoundRect(0, 0, getWidth(), getHeight(), unit * 14, unit * 14, paint);
        paint.setColor(Style.WHITE);
        paint.setTextSize(unit * 11);
        canvas.drawText(title, unit * 10, unit * 16, paint);

        paint.setTextSize(unit * 9);
        paint.setStrokeWidth(unit);
        for (int step = 0; step <= 2; step++) {
            float y = bottom - (bottom - top) * step / 2;
            paint.setColor(0x80FFFFFF);
            canvas.drawText(String.valueOf(step * 50), unit * 8, y + unit * 3, paint);
            paint.setColor(0x22FFFFFF);
            canvas.drawLine(left, y, right, y, paint);
        }
        if (count == 0) return;

        path.rewind();
        float x = right, y = bottom;
        for (int index = values.length - count; index < values.length; index++) {
            x = left + (right - left) * index / (values.length - 1);
            y = bottom - (bottom - top) * values[index] / 100;
            if (path.isEmpty()) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(unit * 2);
        paint.setColor(Style.TEAL);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(x, y, unit * 3.5f, paint);
    }
}
