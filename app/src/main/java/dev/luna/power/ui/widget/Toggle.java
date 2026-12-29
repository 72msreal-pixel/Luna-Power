package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import dev.luna.power.ui.theme.Style;

public class Toggle extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader accent;
    private final int width, height;
    private boolean on;

    public Toggle(Context context) {
        super(context);
        width = Style.dp(context, 30);
        height = Style.dp(context, 16);
        accent = new LinearGradient(0, 0, width, height, Style.ACCENT[0], Style.ACCENT[1], Shader.TileMode.CLAMP);
    }

    public boolean isOn() {
        return on;
    }

    public void set(boolean on) {
        if (this.on == on) return;
        this.on = on;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float half = height / 2f;
        Style.fill(paint, on ? Style.WHITE : 0x30FFFFFF);
        paint.setShader(on ? accent : null);
        canvas.drawRoundRect(0, 0, width, height, half, half, paint);
        paint.setShader(null);
        paint.setColor(Style.WHITE);
        canvas.drawCircle(on ? width - half : half, half, half - Style.dp(getContext(), 2), paint);
    }
}
