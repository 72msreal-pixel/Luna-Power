package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuffXfermode;
import android.graphics.PorterDuff;
import android.graphics.PathMeasure;
import android.graphics.BlurMaskFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.anim.Loop;

public class Wing extends Drawable {
    private static final long SWEEP = 3000;
    private static final int N = 120, REACH = 24;

    private final float[] px = new float[N + 1], py = new float[N + 1];
    private final float[] nx = new float[N + 1], ny = new float[N + 1];
    private final Path blade = new Path();
    private int peak;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path beam = new Path();
    private final float unit;
    private final boolean mirrored;
    private final Loop motion;
    private Bitmap cache;

    public Wing(Context context, boolean mirrored, Loop motion) {
        unit = Style.dp(context, 1);
        this.mirrored = mirrored;
        this.motion = motion;
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        float w = bounds.width(), h = bounds.height();
        if (w <= 0 || h <= 0) return;
        beam.rewind();
        beam.moveTo(w * 0.77f, 0);
        beam.lineTo(w - unit * 16, h * 0.48f);
        beam.lineTo(w * 0.54f, h);
        sample();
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
        paint.setShader(new LinearGradient(0, 0, w, h * 0.5f,
                new int[]{0xD9231A4A, 0xB80A4452, 0x8C12A9BC}, new float[]{0, 0.55f, 1}, Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);
        paint.setShader(null);

        canvas.save();
        canvas.clipPath(body);
        Style.stroke(paint, Style.WHITE, unit);
        paint.setShader(new LinearGradient(w * 0.2f, 0, w, 0, 0x007FF4FF, 0x267FF4FF, Shader.TileMode.CLAMP));
        canvas.drawLines(Native.honeycomb(w, h, unit * 14), paint);
        paint.setShader(null);
        bloom(canvas, unit * 30, 0x6648E8F5, unit * 18);
        canvas.restore();

        Style.stroke(paint, 0xB39FE8FF, unit);
        Path rail = new Path();
        rail.moveTo(px[4] - offset(4), py[4]);
        for (int i = 5; i <= N - 4; i++) rail.lineTo(px[i] - offset(i), py[i]);
        canvas.drawPath(rail, paint);
        for (int i = peak - 20; i <= peak + 20; i += 2) {
            float len = unit * ((i - peak) % 10 == 0 ? 9 : 4), x = px[i] - offset(i);
            canvas.drawLine(x, py[i], x - nx[i] * len, py[i] - ny[i] * len, paint);
        }
        Style.stroke(paint, Style.TEAL, unit * 3);
        for (int k = 29; k < 35; k++)
            for (int i : new int[]{peak - k - 1, peak + k})
                canvas.drawLine(px[i] - offset(i), py[i], px[i + 1] - offset(i + 1), py[i + 1], paint);

        bloom(canvas, unit * 10, 0x808F7BFF, unit * 8);
        bloom(canvas, unit * 4, 0x8035C8FF, unit * 5);
        line(canvas, beam, unit * 1.6f, Style.TEAL);
        ribbon(canvas, peak - 14, peak + 14, unit * 3, 0xFFEAFBFF);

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

    private float offset(int i) {
        float step = Math.max(0, Math.min(1, (28 - Math.abs(i - peak)) / 4f));
        return unit * (12 + 10 * step);
    }

    private void sample() {
        PathMeasure measure = new PathMeasure(beam, false);
        float length = measure.getLength();
        float[] pos = new float[2], tan = new float[2];
        for (int i = 0; i <= N; i++) {
            measure.getPosTan(length * i / N, pos, tan);
            px[i] = pos[0];
            py[i] = pos[1];
            nx[i] = tan[1];
            ny[i] = -tan[0];
            if (i == 0 || px[i] > px[peak]) peak = i;
        }
    }

    private void bloom(Canvas canvas, float width, int color, float radius) {
        Style.stroke(paint, color, width);
        paint.setMaskFilter(new BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL));
        canvas.drawPath(beam, paint);
        paint.setMaskFilter(null);
    }

    private void ribbon(Canvas canvas, int from, int to, float half, int color) {
        from = Math.max(0, from);
        to = Math.min(N, to);
        if (to - from < 2) return;
        blade.rewind();
        blade.moveTo(px[from], py[from]);
        for (int i = from + 1; i < to; i++) edge(i, from, to, half);
        blade.lineTo(px[to], py[to]);
        for (int i = to - 1; i > from; i--) edge(i, from, to, -half);
        blade.close();
        Style.fill(paint, color);
        canvas.drawPath(blade, paint);
    }

    private void edge(int i, int from, int to, float half) {
        float r = half * (float) Math.sqrt(Math.sin(Math.PI * (i - from) / (to - from)));
        blade.lineTo(px[i] + nx[i] * r, py[i] + ny[i] * r);
    }

    private void flow(Canvas canvas) {
        int at = (int) (motion.at(SWEEP) * (N + REACH * 2)) - REACH;
        canvas.save();
        mirror(canvas, getBounds().width());
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        ribbon(canvas, at - REACH, at + REACH, unit * 3, 0x4035C8FF);
        ribbon(canvas, at - 10, at + 10, unit * 1.4f, Style.WHITE);
        paint.setXfermode(null);
        canvas.restore();
    }

    @Override
    public void draw(Canvas canvas) {
        if (cache == null) return;
        canvas.drawBitmap(cache, null, getBounds(), null);
        flow(canvas);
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
