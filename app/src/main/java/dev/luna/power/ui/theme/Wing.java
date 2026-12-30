package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RadialGradient;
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
    private static final long CYCLE = 60000;
    private static final int N = 160;

    private final Paint fx = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] px = new float[N + 1], py = new float[N + 1];
    private final float[] nx = new float[N + 1], ny = new float[N + 1];
    private final Path arc = new Path();
    private final RectF box = new RectF();
    private Bitmap glow;
    private float vertex;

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
        fx.setStrokeCap(Paint.Cap.ROUND);
        fx.setStrokeJoin(Paint.Join.ROUND);
        fx.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        glow = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setShader(new RadialGradient(32, 32, 32,
                new int[]{0xFFFFFFFF, 0xCC7BE6FF, 0x447A5CFF, 0x007A5CFF},
                new float[]{0, 0.2f, 0.55f, 1}, Shader.TileMode.CLAMP));
        new Canvas(glow).drawCircle(32, 32, 32, dot);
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
        paint.setShader(new LinearGradient(0, 0, w, h, 0xF21B1736, 0xE00C3444, Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);
        paint.setShader(null);

        canvas.save();
        canvas.clipPath(body);
        Style.stroke(paint, 0x149FE8FF, unit);
        canvas.drawLines(Native.honeycomb(w, h, unit * 14), paint);
        bloom(canvas, unit * 44, 0x603FD8FF, unit * 22);
        canvas.restore();

        bloom(canvas, unit * 14, 0xAA7A5CFF, unit * 9);
        bloom(canvas, unit * 5, 0xEE35D6FF, unit * 4);
        for (int i = 0; i < N; i++) {
            float taper = (float) Math.sqrt(Math.sin(Math.PI * (i + 0.5f) / N));
            Style.stroke(paint, 0xFFC8F6FF, unit * (0.6f + 2.4f * taper));
            canvas.drawLine(px[i], py[i], px[i + 1], py[i + 1], paint);
        }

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

    private void sample() {
        PathMeasure measure = new PathMeasure(beam, false);
        float length = measure.getLength();
        float[] pos = new float[2], tan = new float[2];
        float far = 0;
        for (int i = 0; i <= N; i++) {
            measure.getPosTan(length * i / N, pos, tan);
            px[i] = pos[0];
            py[i] = pos[1];
            nx[i] = tan[1];
            ny[i] = -tan[0];
            if (pos[0] > far) {
                far = pos[0];
                vertex = i / (float) N;
            }
        }
    }

    private void bloom(Canvas canvas, float width, int color, float radius) {
        Style.stroke(paint, color, width);
        paint.setMaskFilter(new BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL));
        canvas.drawPath(beam, paint);
        paint.setMaskFilter(null);
    }

    private static float rnd(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }

    private void stroke(int color, float alpha, float width) {
        fx.setStyle(Paint.Style.STROKE);
        fx.setColor(color);
        fx.setAlpha((int) (255 * Math.max(0, Math.min(1, alpha))));
        fx.setStrokeWidth(width);
    }

    private void orb(Canvas canvas, float x, float y, float rx, float ry, float alpha) {
        fx.setStyle(Paint.Style.FILL);
        fx.setColor(Style.WHITE);
        fx.setAlpha((int) (255 * Math.max(0, Math.min(1, alpha))));
        box.set(x - rx, y - ry, x + rx, y + ry);
        canvas.drawBitmap(glow, null, box, fx);
    }

    private void arcs(Canvas canvas, int frame) {
        for (int k = 0; k < 3; k++) {
            int seed = frame + k * 7919;
            if (rnd(seed, 1) < 0.25f) continue;
            int from = (int) (rnd(seed, 2) * N * 0.75f);
            int span = (int) (N * (0.1f + 0.15f * rnd(seed, 3)));
            int to = Math.min(N, from + span);
            arc.rewind();
            for (int i = from; i <= to; i += 4) {
                float fade = (float) Math.sin(Math.PI * (i - from) / span);
                float off = (rnd(seed, i) - 0.5f) * unit * 16 * fade;
                float x = px[i] + nx[i] * off, y = py[i] + ny[i] * off;
                if (i == from) arc.moveTo(x, y);
                else arc.lineTo(x, y);
            }
            stroke(0xFF5AAEFF, 0.35f, unit * 4);
            canvas.drawPath(arc, fx);
            stroke(0xFFE6FBFF, 0.5f + 0.5f * rnd(seed, 4), unit);
            canvas.drawPath(arc, fx);
        }
    }

    private void pulses(Canvas canvas, float t) {
        int[] speed = {37, 29, 47, 41};
        for (int k = 0; k < speed.length; k++) {
            float phase = (t * speed[k] / 60 + k * 0.27f) % 1;
            float ease = phase * (0.35f + 0.65f * phase);
            boolean top = k % 2 == 0;
            float head = top ? ease * vertex : 1 - ease * (1 - vertex);
            int at = Math.round(head * N), step = top ? -1 : 1;
            int tail = 8 + (int) (20 * phase);
            for (int j = 0; j < tail; j++) {
                int i = at + step * j, next = i + step;
                if (i < 0 || i > N || next < 0 || next > N) break;
                float life = 1 - j / (float) tail;
                stroke(0xFF55CFFF, life * 0.45f, unit * 9 * life);
                canvas.drawLine(px[i], py[i], px[next], py[next], fx);
                stroke(Style.WHITE, life * life, unit * 3 * life);
                canvas.drawLine(px[i], py[i], px[next], py[next], fx);
            }
            orb(canvas, px[at], py[at], unit * 11, unit * 11, 0.9f);
        }
    }

    private void sparks(Canvas canvas, float t) {
        for (int k = 0; k < 28; k++) {
            float clock = t * (40 + k * 3) / 60 + rnd(k, 0);
            int life = (int) clock;
            float age = clock - life;
            int i = (int) (rnd(k, life + 1) * N);
            float reach = unit * (6 + 26 * rnd(life, k + 9));
            float side = rnd(k, life + 5) < 0.7f ? 1 : -1;
            float out = side * reach * age * (2 - age);
            float x = px[i] + nx[i] * out;
            float y = py[i] + ny[i] * out - unit * 14 * age * age;
            float len = (1 - age) * 0.25f;
            stroke(k % 3 == 0 ? 0xFFB49CFF : 0xFFBDF3FF, 1 - age, unit * (0.8f + rnd(k, 7)));
            canvas.drawLine(x, y, x - nx[i] * out * len, y - ny[i] * out * len + unit * 2, fx);
        }
    }

    private void flow(Canvas canvas) {
        float t = motion.at(CYCLE) * CYCLE / 1000f;
        int frame = (int) (t * 15);
        canvas.save();
        mirror(canvas, getBounds().width());
        arcs(canvas, frame);
        pulses(canvas, t);
        sparks(canvas, t);
        int v = Math.round(vertex * N);
        float beat = 0.75f + 0.25f * rnd(frame, 11);
        orb(canvas, px[v], py[v], unit * 26 * beat, unit * 34 * beat, 0.8f * beat);
        orb(canvas, px[v], py[v], unit * 70 * beat, unit * 2.5f, beat);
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
