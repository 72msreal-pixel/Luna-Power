package dev.luna.power.ui.theme;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;

final class Gloss extends GradientDrawable {
    private final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF top = new RectF();
    private final float inset, corner;

    Gloss(int[] colors, float inset, float corner) {
        super(Orientation.TL_BR, colors);
        this.inset = inset;
        this.corner = corner;
    }

    @Override
    protected void onBoundsChange(Rect area) {
        super.onBoundsChange(area);
        top.set(area);
        top.inset(inset, inset);
        top.bottom = area.top + area.height() * 0.45f;
        shine.setShader(new LinearGradient(0, top.top, 0, top.bottom, 0x66FFFFFF, 0x14FFFFFF, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        canvas.drawRoundRect(top, corner, corner, shine);
    }
}
