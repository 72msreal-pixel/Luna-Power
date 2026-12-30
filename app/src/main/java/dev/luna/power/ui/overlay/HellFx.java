package dev.luna.power.ui.overlay;

import android.graphics.*;
import java.util.Random;

/** Procedural fire (warped value noise) plus spark streaks, additively blended. */
final class HellFx {
    private static final int W = 160, H = 72;
    private final Bitmap frame = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
    private final int[] pixels = new int[W * H];
    private final float[] grid = new float[65536];
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF area = new RectF();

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
        for (int y = 0; y < H; y++) {
            float depth = y / (H - 1f);
            for (int x = 0; x < W; x++) {
                float warp = noise(x * .05f, y * .05f + t * 2) - .5f;
                float n = noise(16 + x * .09f + warp * 2, y * .07f + t * 4) * .65f
                        + noise(x * .21f, y * .15f + t * 8) * .35f;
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
