package dev.luna.power.ui.overlay;

import android.graphics.*;
import android.os.Build;
import java.util.Random;

/** Procedural fire (warped value noise) plus spark streaks, additively blended. */
final class HellFx {
    private static final int W = 320, H = 144;
    private final Bitmap frame = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
    private final int[] pixels = new int[W * H];
    private final float[] grid = new float[65536];
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF area = new RectF();

    private static final String FIRE = ""
            + "uniform float2 res;\n"
            + "uniform float time;\n"
            + "uniform float grow;\n"
            + "float rnd(float2 p) {\n"
            + "  float3 q = fract(float3(p.x, p.y, p.x) * 0.1031);\n"
            + "  q += dot(q, q.yzx + 33.33);\n"
            + "  return fract((q.x + q.y) * q.z);\n"
            + "}\n"
            + "float vn(float2 p) {\n"
            + "  float2 i = floor(p), f = fract(p);\n"
            + "  f = f * f * (3.0 - 2.0 * f);\n"
            + "  return mix(mix(rnd(i), rnd(i + float2(1.0, 0.0)), f.x),\n"
            + "             mix(rnd(i + float2(0.0, 1.0)), rnd(i + float2(1.0, 1.0)), f.x), f.y);\n"
            + "}\n"
            + "float fbm(float2 p) {\n"
            + "  float n = 0.0, a = 0.5;\n"
            + "  for (int i = 0; i < 4; i++) {\n"
            + "    n += a * vn(p);\n"
            + "    p = p * 2.03 + float2(1.7, 9.2);\n"
            + "    a *= 0.5;\n"
            + "  }\n"
            + "  return n / 0.9375;\n"
            + "}\n"
            + "// one layer of tongues: stretched noise, bent more the higher it rises, then eroded\n"
            + "half4 layer(float2 uv, float size, float freq, float t) {\n"
            + "  float h = size * (0.55 + 0.9 * vn(float2(uv.x * 2.6, t * 0.9)));\n"
            + "  float lift = clamp(uv.y / h, 0.0, 1.0);\n"
            + "  float2 q = float2(uv.x * freq, (uv.y - t * 0.55) * freq * 0.45);\n"
            + "  q.x += (vn(q * 1.6 - float2(0.0, t * 1.3)) - 0.5) * 1.6 * lift;\n"
            + "  float n = fbm(q);\n"
            + "  float gap = abs(vn(q * float2(2.3, 1.7) - float2(0.0, t * 2.0)) - 0.5);\n"
            + "  float heat = 1.0 - uv.y / h + (n - 0.5) * (0.8 + 1.6 * lift) - gap * lift * 0.9;\n"
            + "  heat = clamp(heat, 0.0, 1.0) * (0.55 + 0.6 * n);\n"
            + "  float a = smoothstep(0.03, 0.3, heat) * 0.94;\n"
            + "  float3 c = float3(min(1.0, heat * 2.3), 1.05 * pow(heat, 1.9), 0.7 * pow(heat, 5.0));\n"
            + "  return half4(min(c, float3(1.0)) * a, a);\n"
            + "}\n"
            + "half4 main(float2 xy) {\n"
            + "  float2 uv = float2(xy.x, res.y - xy.y) / res.y;\n"
            + "  if (uv.y > 0.62) return half4(0.0);\n"
            + "  half4 back = layer(uv + float2(7.3, 0.0), 0.30 * grow, 6.0, time * 0.7) * 0.55;\n"
            + "  half4 front = layer(uv, 0.21 * grow, 9.0, time);\n"
            + "  half4 c = front + back * (1.0 - front.a);\n"
            + "  float glow = exp(-uv.y * 5.5) * 0.4 * grow * (0.85 + 0.3 * vn(float2(time * 6.0, 0.5)));\n"
            + "  c.rgb = min(c.rgb + float3(1.0, 0.24, 0.03) * glow, float3(1.0));\n"
            + "  c.a = max(c.a, max(c.r, glow));\n"
            + "  return c;\n"
            + "}\n";
    private final RuntimeShader shader = Build.VERSION.SDK_INT >= 33 ? new RuntimeShader(FIRE) : null;
    private final Paint gpu = new Paint();

    HellFx() {
        Random random = new Random(7);
        for (int i = 0; i < grid.length; i++) grid[i] = random.nextFloat();
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
    }

    private float noise(float x, float y) {
        int i = (int) x, j = (int) y;
        float u = x - i, v = y - j;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        int a = (j & 255) << 8, b = (j + 1 & 255) << 8, l = i & 255, r = i + 1 & 255;
        float top = grid[a | l] + (grid[a | r] - grid[a | l]) * u;
        float low = grid[b | l] + (grid[b | r] - grid[b | l]) * u;
        return top + (low - top) * v;
    }

    void draw(Canvas canvas, float w, float h, float t, float unit) {
        if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated()) {
            shader.setFloatUniform("res", w, h);
            shader.setFloatUniform("time", t);
            float rise = 1 - Math.min(1, t / .7f);
            shader.setFloatUniform("grow", Math.max(.05f, (1 - rise * rise * rise) * (1 + rise * .9f)));
            gpu.setShader(shader);
            canvas.drawRect(0, h * .38f, w, h, gpu);
        } else {
            flames(canvas, w, h, t);
        }
        sparks(canvas, w, h, t, unit);
    }

    /** Android 12 and older: the same idea on the CPU, at lower detail. */
    private void flames(Canvas canvas, float w, float h, float t) {
        for (int y = 0; y < H; y++) {
            float depth = y / (H - 1f), gy = y * .5f;
            for (int x = 0; x < W; x++) {
                float gx = x * .5f;
                float warp = noise(gx * .05f, gy * .05f + t * 2) - .5f;
                float n = noise(16 + gx * .09f + warp * 2, gy * .07f + t * 4) * .65f
                        + noise(gx * .21f, gy * .15f + t * 8) * .35f
                        + (noise(gx * .5f, gy * .3f + t * 12) - .5f) * .25f;
                float heat = Math.max(0, Math.min(1, n * 2.2f + depth * 1.3f - 1.85f));
                pixels[y * W + x] = Color.argb((int) (Math.min(1, heat * 1.5f) * 235),
                        (int) Math.min(255, 110 + heat * 380), (int) (heat * heat * 220),
                        (int) (Math.max(0, heat - .7f) * 500));
            }
        }
        frame.setPixels(pixels, 0, W, 0, 0, W, H);
        area.set(0, h * .5f, w, h);
        paint.setAlpha(255);
        canvas.drawBitmap(frame, null, area, paint);
    }

    /** Embers that sway as they rise: white-hot when born, red as they cool, drawn along their path. */
    private void sparks(Canvas canvas, float w, float h, float t, float unit) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 46; i++) {
            float speed = .3f + grid[i] * .45f, life = (t * speed + grid[i + 99]) % 1;
            float tail = Math.max(0, life - .05f), reach = h * (.3f + grid[i + 300] * .5f);
            float base = grid[i + 200] * w, size = unit * (.5f + grid[i + 400] * grid[i + 400] * 1.8f);
            float x = base + sway(i, life, unit), x0 = base + sway(i, tail, unit);
            float y = h * .96f - life * reach, y0 = h * .96f - tail * reach;
            int color = life < .25f ? 0xFFFFE9B0 : life < .6f ? 0xFFFF9A2E : 0xFFE8401C;
            float fade = (1 - life) * Math.min(1, life * 8) * (.7f + .3f * noise(i, t * 14));
            streak(canvas, x0, y0, x, y, size, color, fade);
        }
    }

    private float sway(int i, float life, float unit) {
        return (float) Math.sin(life * 9 + i) * unit * 14 * life + (noise(i, life * 4) - .5f) * unit * 40 * life;
    }

    private void streak(Canvas canvas, float x0, float y0, float x, float y, float size, int color, float fade) {
        paint.setColor(color);
        paint.setAlpha((int) (60 * fade));
        paint.setStrokeWidth(size * 4);
        canvas.drawLine(x0, y0, x, y, paint);
        paint.setAlpha((int) (255 * fade));
        paint.setStrokeWidth(size);
        canvas.drawLine(x0, y0, x, y, paint);
    }

    /** Ignition: warm flash, a horizontal lens flare where the card splits open, embers thrown outward. */
    void burst(Canvas canvas, float w, float h, float age, float unit) {
        if (age >= .9f) return;
        float cx = w / 2, cy = h / 2;
        float flash = Math.max(0, 1 - age / .22f);
        canvas.drawColor(Color.argb((int) (80 * flash * flash), 255, 110, 40), PorterDuff.Mode.ADD);
        float line = Math.max(0, 1 - age / .45f), half = w * (.15f + .4f * (1 - line * line));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 6; i++) {
            float len = half * (1 - i * .13f);
            streak(canvas, cx - len, cy, cx + len, cy, unit * 2.2f * line, i < 3 ? 0xFFFF5A28 : 0xFFFFD9A0, line * .5f);
        }
        float p = age / .9f;
        for (int i = 0; i < 80; i++) {
            double angle = grid[i + 500] * Math.PI * 2;
            float dx = (float) Math.cos(angle), dy = (float) Math.sin(angle) * .55f;
            float far = unit * (90 + 230 * grid[i + 600]);
            float now = 1 - (float) Math.pow(1 - p, 3), before = 1 - (float) Math.pow(1 - Math.max(0, p - .07f), 3);
            float sx = cx + dx * unit * 120, sy = cy + dy * unit * 120, up = unit * 50;
            streak(canvas, sx + dx * far * before, sy + dy * far * before - up * p * p,
                    sx + dx * far * now, sy + dy * far * now - up * p * p,
                    unit * (.6f + grid[i + 700] * 1.4f) * (1 - p * .5f),
                    p < .2f ? 0xFFFFE9B0 : 0xFFFF7A24, (1 - p) * (1 - p));
        }
    }
}
