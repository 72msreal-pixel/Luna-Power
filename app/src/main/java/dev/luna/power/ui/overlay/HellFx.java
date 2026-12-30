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
            + "float warp(float2 p) {\n"
            + "  return 0.5 * vn(p) + 0.25 * vn(p * 2.03 + float2(1.7, 9.2));\n"
            + "}\n"
            + "half4 main(float2 xy) {\n"
            + "  float2 uv = float2(xy.x, res.y - xy.y) / (res.y * 0.5);\n"
            + "  if (uv.y > 1.2) return half4(0.0);\n"
            + "  float2 p = float2(uv.x * 5.0, uv.y * 2.4 - time * 2.6);\n"
            + "  float2 w = float2(warp(p - float2(0.0, time)), warp(p + float2(5.2, 1.3)));\n"
            + "  float2 s = p + 1.4 * (w - 0.375);\n"
            + "  float n = 0.0, a = 0.5;\n"
            + "  for (int i = 0; i < 5; i++) {\n"
            + "    n += a * vn(s);\n"
            + "    s = s * 2.03 + float2(1.7, 9.2);\n"
            + "    a *= 0.5;\n"
            + "  }\n"
            + "  float heat = clamp((n - 0.48) * 2.8 + 0.78 - uv.y * 1.45, 0.0, 1.0);\n"
            + "  float alpha = smoothstep(0.02, 0.3, heat);\n"
            + "  float3 c = mix(float3(0.45, 0.02, 0.0), float3(1.0, 0.3, 0.02), smoothstep(0.1, 0.5, heat));\n"
            + "  c = mix(c, float3(1.0, 0.68, 0.14), smoothstep(0.48, 0.8, heat));\n"
            + "  c = mix(c, float3(1.0, 0.9, 0.6), 0.8 * smoothstep(0.9, 1.0, heat));\n"
            + "  return half4(c * alpha, alpha);\n"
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
            gpu.setShader(shader);
            canvas.drawRect(0, h * .4f, w, h, gpu);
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

    private void sparks(Canvas canvas, float w, float h, float t, float unit) {
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 34; i++) {
            float life = (t * (.35f + grid[i] * .5f) + grid[i + 99]) % 1;
            float x = grid[i + 200] * w + (noise(i, t * 2 + i) - .5f) * unit * 70;
            float y = h - life * h * (.45f + grid[i + 300] * .5f);
            paint.setColor(life < .4f ? 0xFFFFD27A : 0xFFFF5A2A);
            paint.setAlpha((int) (255 * (1 - life)));
            paint.setStrokeWidth(unit * (.6f + grid[i + 400]));
            canvas.drawLine(x, y, x - (noise(i, t * 2 + i + .1f) - .5f) * unit * 12, y + unit * 9 * (1 - life), paint);
        }
    }
}
