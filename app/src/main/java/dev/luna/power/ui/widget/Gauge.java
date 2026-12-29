package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import dev.luna.power.ui.theme.Style;

public class Gauge extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String unit;
    private String value = "--";

    public Gauge(Context context, String unit) {
        super(context);
        this.unit = unit;
        paint.setTextAlign(Paint.Align.CENTER);
    }

    public void show(String value) {
        this.value = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float x = getWidth() / 2f, h = getHeight(), r = Math.min(x, h) * 0.8f;
        paint.setStyle(Paint.Style.STROKE);
        for (int ring = 0; ring < 3; ring++) {
            float size = r * (1 - ring * 0.25f), y = h * 0.68f - ring * h * 0.05f;
            paint.setStrokeWidth(Style.dp(getContext(), 4 - ring));
            paint.setColor(ring == 1 ? Style.PURPLE : Style.TEAL);
            canvas.drawOval(x - size, y - size * 0.3f, x + size, y + size * 0.3f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Style.WHITE);
        paint.setTextSize(h * 0.28f);
        canvas.drawText(value, x, h * 0.34f, paint);
        paint.setTextSize(h * 0.12f);
        canvas.drawText(unit, x, h * 0.96f, paint);
    }
}
