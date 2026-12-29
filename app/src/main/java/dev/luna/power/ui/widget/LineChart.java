package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import dev.luna.power.ui.theme.Style;

public class LineChart extends View {
    private final float[] values = new float[40];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int color;
    private float max;

    public LineChart(Context context, int color, float max) {
        super(context);
        this.color = color;
        this.max = max;
        setBackground(Style.box(context, Style.CARD, color));
    }

    public void push(float value) {
        System.arraycopy(values, 1, values, 0, values.length - 1);
        values[values.length - 1] = value;
        max = Math.max(max, value);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float pad = Style.dp(getContext(), 8), width = getWidth() - 2 * pad, height = getHeight() - 2 * pad;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1);
        paint.setColor(0x33FFFFFF);
        for (int line = 0; line <= 4; line++)
            canvas.drawLine(pad, pad + height * line / 4, pad + width, pad + height * line / 4, paint);
        path.rewind();
        for (int index = 0; index < values.length; index++) {
            float x = pad + width * index / (values.length - 1), y = pad + height * (1 - values[index] / max);
            if (index == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        paint.setStrokeWidth(Style.dp(getContext(), 2));
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }
}
