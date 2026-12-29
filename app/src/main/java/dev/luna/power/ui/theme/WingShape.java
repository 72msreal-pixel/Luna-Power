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
    private static final int BLOCKS = 36;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float cut, bar, gap;
    private final boolean mirrored;

    public WingShape(Context context, boolean mirrored) {
        cut = Style.dp(context, 40);
        bar = Style.dp(context, 12);
        gap = Style.dp(context, 2);
        this.mirrored = mirrored;
    }

    @Override
    public void draw(Canvas canvas) {
        float w = getBounds().width(), h = getBounds().height(), mid = h * 0.45f;
        canvas.save();
        if (mirrored) canvas.scale(-1, 1, w / 2, 0);

        path.rewind();
        path.lineTo(edge(0, w, h) - bar / 2, 0);
        path.lineTo(w - bar / 2, mid);
        path.lineTo(edge(h, w, h) - bar / 2, h);
        path.lineTo(0, h);
        path.close();
        paint.setShader(new LinearGradient(0, 0, w, h, 0xF21B1736, 0xD90C3444, Shader.TileMode.CLAMP));
        canvas.drawPath(path, paint);

        paint.setShader(new LinearGradient(0, 0, 0, h,
            new int[]{Style.TEAL, Style.PURPLE, Style.TEAL}, null, Shader.TileMode.CLAMP));
        float wave = SystemClock.uptimeMillis() % 2400 / 2400f * BLOCKS;
        for (int block = 0; block < BLOCKS; block++) {
            float top = h * block / BLOCKS, bottom = h * (block + 1) / BLOCKS - gap;
            path.rewind();
            path.moveTo(edge(top, w, h) - bar, top + gap * 2);
            path.lineTo(edge(top, w, h), top);
            path.lineTo(edge(bottom, w, h), bottom - gap * 2);
            path.lineTo(edge(bottom, w, h) - bar, bottom);
            path.close();
            paint.setAlpha(Math.abs(wave - block) < 2 ? 255 : 150);
            canvas.drawPath(path, paint);
        }
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(gap);
        for (float shift : new float[]{gap * 2, -bar - gap * 2}) {
            path.rewind();
            path.moveTo(edge(0, w, h) + shift, 0);
            path.lineTo(w + shift, h * 0.45f);
            path.lineTo(edge(h, w, h) + shift, h);
            canvas.drawPath(path, paint);
        }
        paint.setStyle(Paint.Style.FILL);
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
