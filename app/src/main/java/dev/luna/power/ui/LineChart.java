package dev.luna.power.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;

public class LineChart extends View {
    private static final int SIZE = 30;

    private final Deque<Integer> values = new ArrayDeque<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public LineChart(Context context) {
        super(context);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    public void add(int value) {
        values.addLast(value);
        if (values.size() > SIZE) values.removeFirst();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float edge = Glass.dp(getContext(), 4);
        float width = getWidth() - 2 * edge, height = getHeight() - 2 * edge;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Glass.dp(getContext(), 1));
        paint.setColor(Glass.EDGE);
        for (int line = 0; line <= 3; line++) {
            float y = edge + height * line / 3;
            canvas.drawLine(edge, y, edge + width, y, paint);
        }
        if (values.isEmpty()) return;

        float top = Math.max(60, Collections.max(values));
        float x = edge, y = edge;
        int index = SIZE - values.size();
        path.reset();
        for (int value : values) {
            x = edge + width * index++ / (SIZE - 1);
            y = edge + height * (1 - value / top);
            if (path.isEmpty()) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        paint.setColor(Glass.ACCENT);
        paint.setStrokeWidth(Glass.dp(getContext(), 2));
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(x, y, edge, paint);
    }
}
