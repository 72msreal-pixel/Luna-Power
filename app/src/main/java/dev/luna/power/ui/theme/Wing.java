package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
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

public class Wing extends Drawable {
    private static final int STEPS = 24, DASH = 60, GAP = 120, SPEED = 220;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path beam = new Path();
    private final DashPathEffect[] dashes = new DashPathEffect[STEPS];
    private final float unit;
    private final boolean mirrored;
    private Bitmap cache;

    public Wing(Context context, boolean mirrored) {
        unit = Style.dp(context, 1);
        this.mirrored = mirrored;
        paint.setStrokeCap(Paint.Cap.ROUND);
        float[] pattern = {unit * DASH, unit * GAP};
        float period = unit * (DASH + GAP);
        for (int step = 0; step < STEPS; step++)
            dashes[step] = new DashPathEffect(pattern, period - period * step / STEPS);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        float w = bounds.width(), h = bounds.height();
        if (w <= 0 || h <= 0) return;
        beam.rewind();
        beam.moveTo(w * 0.77f, 0);
        beam.lineTo(w - unit * 8, h * 0.48f);
        beam.lineTo(w * 0.54f, h);
        cache = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888);
        render(new Canvas(cache), w, h);
    }

    private void render(Canvas canvas, float w, float h) {
        Path body = new Path(beam);
        body.lineTo(0, h);
        body.lineTo(0, 0);
        body.close();

        canvas.save();
        mirror(canvas, w);
        Style.fill(paint, Style.WHITE);
        paint.setShader(new LinearGradient(0, 0, w, h, 0xF21B1736, 0xE00C3444, Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);
        paint.setShader(null);

        canvas.save();
        canvas.clipPath(body);
        line(canvas, grid(w, h), unit, 0x149FE8FF);
        canvas.translate(-unit * 14, 0);
        line(canvas, beam, unit, 0x558F7BFF);
        canvas.restore();

        line(canvas, beam, unit * 16, 0x228F7BFF);
        line(canvas, beam, unit * 8, 0x668F7BFF);
        line(canvas, beam, unit * 3, Style.TEAL);

        float gap = unit * 8, arm = unit * 22;
        Style.stroke(paint, Style.TEAL, unit * 2);
        for (float y : new float[]{gap, h - gap}) {
            canvas.drawLine(gap, y, gap + arm, y, paint);
            canvas.drawLine(gap, y, gap, y == gap ? y + arm : y - arm, paint);
        }
        canvas.restore();

        Style.fill(paint, 0x889FE8FF);
        paint.setTextSize(unit * 9);
        paint.setTextAlign(mirrored ? Paint.Align.RIGHT : Paint.Align.LEFT);
        canvas.drawText(mirrored ? "SYSTEM // LINK" : "LUNA // BOOST", mirrored ? w - unit * 36 : unit * 36, h - unit * 10, paint);
    }

    private Path grid(float w, float h) {
        Path grid = new Path();
        float size = unit * 14;
        for (int row = 0; row * size * 1.5f < h; row++)
            for (float x = row % 2 * size * 0.87f; x < w; x += size * 1.74f)
                for (int corner = 0; corner <= 6; corner++) {
                    double angle = Math.PI / 3 * corner + Math.PI / 6;
                    float px = x + size * (float) Math.cos(angle), py = row * size * 1.5f + size * (float) Math.sin(angle);
                    if (corner == 0) grid.moveTo(px, py);
                    else grid.lineTo(px, py);
                }
        return grid;
    }

    @Override
    public void draw(Canvas canvas) {
        if (cache == null) return;
        canvas.drawBitmap(cache, null, getBounds(), null);
        canvas.save();
        mirror(canvas, getBounds().width());
        long step = SystemClock.uptimeMillis() * SPEED * STEPS / (1000 * (DASH + GAP));
        paint.setPathEffect(dashes[(int) (step % STEPS)]);
        line(canvas, beam, unit * 7, 0xCC9FE8FF);
        line(canvas, beam, unit * 2, Style.WHITE);
        paint.setPathEffect(null);
        canvas.restore();
    }

    private void mirror(Canvas canvas, float width) {
        if (mirrored) canvas.scale(-1, 1, width / 2, 0);
    }

    private void line(Canvas canvas, Path path, float width, int color) {
        Style.stroke(paint, color, width);
        canvas.drawPath(path, paint);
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
