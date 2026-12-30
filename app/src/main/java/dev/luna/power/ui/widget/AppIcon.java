package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import dev.luna.power.ui.theme.HeatTint;
import dev.luna.power.ui.theme.Style;

public class AppIcon extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path circle = new Path();
    private final Drawable icon;
    private final float unit;
    private boolean chosen;

    public AppIcon(Context context, Drawable icon) {
        super(context);
        this.icon = icon;
        unit = Style.dp(context, 1);
    }

    public void mark(boolean chosen) {
        this.chosen = chosen;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int side = (int) (getWidth() - unit * 6);
        float left = (getWidth() - side) / 2f, top = getHeight() - side;
        circle.rewind();
        circle.addCircle(left + side / 2f, top + side / 2f, side / 2f, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(circle);
        canvas.translate(left, top);
        if (icon instanceof AdaptiveIconDrawable) {
            AdaptiveIconDrawable adaptive = (AdaptiveIconDrawable) icon;
            layer(canvas, adaptive.getBackground(), side, side / 4);
            layer(canvas, adaptive.getForeground(), side, side / 4);
        } else layer(canvas, icon, side, 0);
        canvas.restore();

        float radius = unit * 9, x = getWidth() - radius - unit, y = radius + unit, arm = unit * 4;
        Style.fill(paint, HeatTint.tone(0xF21B1736));
        canvas.drawCircle(x, y, radius, paint);
        Style.stroke(paint, HeatTint.tone(Style.TEAL), unit * 1.5f);
        canvas.drawCircle(x, y, radius, paint);
        canvas.drawLine(x - arm, y, x + arm, y, paint);
        if (!chosen) canvas.drawLine(x, y - arm, x, y + arm, paint);
    }

    private void layer(Canvas canvas, Drawable drawable, int side, int bleed) {
        if (drawable == null) return;
        drawable.setBounds(-bleed, -bleed, side + bleed, side + bleed);
        drawable.draw(canvas);
    }
}
