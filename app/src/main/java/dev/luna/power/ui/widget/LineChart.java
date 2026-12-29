package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import dev.luna.power.core.Memory;
import dev.luna.power.ui.theme.Style;

public class LineChart extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Memory memory;
    private final float unit;

    public LineChart(Context context, Memory memory) {
        super(context);
        this.memory = memory;
        unit = Style.dp(context, 1);
        setBackground(Style.glass(context, false));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float left = unit * 30, right = getWidth() - unit * 10, top = unit * 26, bottom = getHeight() - unit * 10;
        float low = Float.MAX_VALUE, high = 0;
        int first = memory.history.length - memory.count;
        for (int index = first; index < memory.history.length; index++) {
            low = Math.min(low, memory.history[index]);
            high = Math.max(high, memory.history[index]);
        }
        if (memory.count == 0) return;
        float middle = (low + high) / 2, half = Math.max((high - low) * 0.6f, 0.05f);
        low = middle - half;
        high = middle + half;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Style.WHITE);
        paint.setTextSize(unit * 11);
        canvas.drawText(memory.summary(), unit * 10, unit * 16, paint);
        paint.setTextSize(unit * 8);
        paint.setStrokeWidth(unit);
        for (int step = 0; step <= 2; step++) {
            float y = bottom - (bottom - top) * step / 2;
            paint.setColor(0x80FFFFFF);
            canvas.drawText(String.format("%.2f", low + (high - low) * step / 2), unit * 6, y + unit * 3, paint);
            paint.setColor(0x22FFFFFF);
            canvas.drawLine(left, y, right, y, paint);
        }

        path.rewind();
        float x = right, y = bottom;
        for (int index = first; index < memory.history.length; index++) {
            x = left + (right - left) * (index - first) / Math.max(1, memory.count - 1);
            y = bottom - (bottom - top) * (memory.history[index] - low) / (high - low);
            if (index == first) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(unit * 5);
        paint.setColor(0x409FE8FF);
        canvas.drawPath(path, paint);
        paint.setStrokeWidth(unit * 1.5f);
        paint.setColor(Style.TEAL);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(x, y, unit * 3, paint);
    }
}
