package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

public class WingShape extends Drawable {
    private static final int BLOCKS = 16;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float cut, bar;
    private final boolean mirrored;

    public WingShape(Context context, boolean mirrored) {
        cut = Style.dp(context, 40);
        bar = Style.dp(context, 14);
        this.mirrored = mirrored;
    }

    @Override
    public void draw(Canvas canvas) {
        float w = getBounds().width(), h = getBounds().height(), mid = h * 0.45f;
        canvas.save();
        if (mirrored) canvas.scale(-1, 1, w / 2, 0);

        path.rewind();
        path.lineTo(edge(0, w, h), 0);
        path.lineTo(w, mid);
        path.lineTo(edge(h, w, h), h);
        path.lineTo(0, h);
        path.close();
        paint.setShader(new LinearGradient(0, 0, w, h, 0xF21B1736, 0xD90C3444, Shader.TileMode.CLAMP));
        canvas.drawPath(path, paint);

        paint.setShader(new LinearGradient(0, 0, 0, h, Style.PURPLE, Style.TEAL, Shader.TileMode.CLAMP));
        float wave = SystemClock.uptimeMillis() % 1600 / 1600f * BLOCKS;
        for (int block = 0; block < BLOCKS; block++) {
            float top = h * block / BLOCKS, bottom = h * (block + 0.8f) / BLOCKS;
            path.rewind();
            path.moveTo(edge(top, w, h) - bar, top);
            path.lineTo(edge(top, w, h), top);
            path.lineTo(edge(bottom, w, h), bottom);
            path.lineTo(edge(bottom, w, h) - bar, bottom);
            path.close();
            paint.setAlpha(90 + (int) (165 * Math.max(0, 1 - Math.abs(wave - block) / 3)));
            canvas.drawPath(path, paint);
        }
        paint.setAlpha(255);
        canvas.restore();
        invalidateSelf();
    }

    private float edge(float y, float w, float h) {
        float mid = h * 0.45f;
        return w - cut * (y < mid ? 1 - y / mid : (y - mid) / (h - mid));
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
