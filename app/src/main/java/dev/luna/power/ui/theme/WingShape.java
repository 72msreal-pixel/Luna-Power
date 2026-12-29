package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

public class WingShape extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path body = new Path(), beam = new Path(), grid = new Path();
    private final float unit;
    private final boolean mirrored;

    public WingShape(Context context, boolean mirrored) {
        unit = Style.dp(context, 1);
        this.mirrored = mirrored;
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        float w = bounds.width(), h = bounds.height(), mid = h * 0.48f, size = unit * 14;
        beam.rewind();
        beam.moveTo(w * 0.77f, 0);
        beam.lineTo(w - unit * 8, mid);
        beam.lineTo(w * 0.54f, h);
        body.set(beam);
        body.lineTo(0, h);
        body.lineTo(0, 0);
        body.close();
        grid.rewind();
        for (int row = 0; row * size * 1.5f < h; row++)
            for (float x = row % 2 * size * 0.87f; x < w; x += size * 1.74f)
                for (int corner = 0; corner <= 6; corner++) {
                    double angle = Math.PI / 3 * corner + Math.PI / 6;
                    float px = x + size * (float) Math.cos(angle), py = row * size * 1.5f + size * (float) Math.sin(angle);
                    if (corner == 0) grid.moveTo(px, py);
                    else grid.lineTo(px, py);
                }
    }

    @Override
    public void draw(Canvas canvas) {
        float w = getBounds().width(), h = getBounds().height(), time = SystemClock.uptimeMillis() % 100000;
        canvas.save();
        if (mirrored) canvas.scale(-1, 1, w / 2, 0);

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h, 0xF21B1736, 0xE00C3444, Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);
        paint.setShader(null);

        canvas.save();
        canvas.clipPath(body);
        line(canvas, grid, unit, 0x149FE8FF);
        float scan = time / 4000 % 1 * h;
        paint.setShader(new LinearGradient(0, scan - unit * 40, 0, scan, 0x009FE8FF, 0x229FE8FF, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(0, scan - unit * 40, w, scan, paint);
        paint.setShader(null);
        canvas.translate(-unit * 14, 0);
        line(canvas, beam, unit, 0x558F7BFF);
        canvas.restore();

        line(canvas, beam, unit * 16, 0x228F7BFF);
        line(canvas, beam, unit * 8, 0x668F7BFF);
        line(canvas, beam, unit * 3, Style.TEAL);
        paint.setPathEffect(new DashPathEffect(new float[]{unit * 60, unit * 120}, -time / 1000 * unit * 220));
        line(canvas, beam, unit * 7, 0xCC9FE8FF);
        line(canvas, beam, unit * 2, Style.WHITE);
        paint.setPathEffect(null);

        float gap = unit * 8, arm = unit * 22;
        for (float y : new float[]{gap, h - gap}) {
            float turn = y == gap ? arm : -arm;
            line(canvas, gap, y, gap + arm, y);
            line(canvas, gap, y, gap, y + turn);
        }
        canvas.restore();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x889FE8FF);
        paint.setTextSize(unit * 9);
        paint.setTextAlign(mirrored ? Paint.Align.RIGHT : Paint.Align.LEFT);
        canvas.drawText(mirrored ? "SYSTEM // LINK" : "LUNA // BOOST", mirrored ? w - unit * 36 : unit * 36, h - unit * 10, paint);
        invalidateSelf();
    }

    private void line(Canvas canvas, Path path, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }

    private void line(Canvas canvas, float x1, float y1, float x2, float y2) {
        paint.setStrokeWidth(unit * 2);
        paint.setColor(Style.TEAL);
        canvas.drawLine(x1, y1, x2, y2, paint);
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
