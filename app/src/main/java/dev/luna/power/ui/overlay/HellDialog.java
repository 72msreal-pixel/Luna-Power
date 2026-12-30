package dev.luna.power.ui.overlay;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import dev.luna.power.R;
import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.anim.Loop;
import dev.luna.power.ui.theme.Style;

public final class HellDialog extends FrameLayout {
    public static final int[] HOT = {0xE6FF4A3D, 0xCC8A1230};
    private static final int RED = 0xFFFF5A48, PALE = 0xFFFFD9D2;
    private static HellDialog open;
    private final Loop motion = new Loop(this::tick);
    private final HellFx fx = new HellFx();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long born = SystemClock.uptimeMillis();
    private final boolean animate = ValueAnimator.areAnimatorsEnabled();
    private final Card card;

    private HellDialog(Context context, Runnable accept) {
        super(context);
        setWillNotDraw(false);
        setBackgroundColor(0xD90B0A18);
        setOnClickListener(v -> dismiss());
        card = new Card(context);
        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView skull = Style.image(context, R.drawable.skull);
        skull.setColorFilter(RED);
        head.addView(skull, dp(28), dp(28));
        TextView title = Style.text(context, "Bật Địa ngục?", 20, Style.WHITE);
        title.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        title.setPadding(dp(10), 0, 0, 0);
        head.addView(title);
        card.addView(head, -1, -2);
        spec("Chống nóng phần mềm", "Tắt", 12);
        spec("Xung nhịp", "Khoá tối đa", 6);
        spec("Tự về Cân bằng khi pin", "50°C", 6);
        TextView note = Style.text(context, "Đừng cắm sạc khi chơi. Máy có thể đơ, pin mau chai.", 11, PALE);
        note.setPadding(0, dp(10), 0, dp(14));
        card.addView(note, -1, -2);
        LinearLayout row = new LinearLayout(context);
        card.addView(row, -1, -2);
        button(row, "Không", Style.glass(context, false), HellDialog::dismiss);
        GradientDrawable hot = Style.glass(context, true);
        hot.setColors(HOT);
        button(row, "Tiếp tục", hot, () -> {
            dismiss();
            accept.run();
        });
        addView(card, new LayoutParams(dp(344), -2, Gravity.CENTER));
    }

    private int dp(int value) {
        return Style.dp(getContext(), value);
    }

    private void spec(String name, String value, int top) {
        LinearLayout line = new LinearLayout(getContext());
        line.setPadding(0, dp(top), 0, 0);
        line.addView(Style.text(getContext(), name, 12, Style.TEAL), new LinearLayout.LayoutParams(0, -2, 1));
        line.addView(Style.text(getContext(), value, 12, Style.WHITE));
        card.addView(line, -1, -2);
    }

    private void button(LinearLayout row, String label, GradientDrawable back, Runnable action) {
        TextView view = Style.text(getContext(), label, 13, Style.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setBackground(back);
        Style.pressable(view, action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(40), 1);
        params.setMargins(dp(4), 0, dp(4), 0);
        row.addView(view, params);
    }

    private float age() {
        return animate ? (SystemClock.uptimeMillis() - born) / 1000f : 1;
    }

    private void tick() {
        card.invalidate();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float age = age(), unit = dp(1);
        fx.draw(canvas, getWidth(), getHeight(), age, unit);
        if (age < .5f) {
            float p = age / .5f;
            Style.stroke(paint, RED, unit * 14 * (1 - p));
            paint.setAlpha((int) (255 * (1 - p)));
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, p * getWidth() * .6f, paint);
            paint.setAlpha(255);
        }
    }

    /** Same build as the side wings: honeycomb, blurred rail, bright core, running light. */
    private final class Card extends LinearLayout {
        private final Path edge = new Path();
        private Bitmap cache;
        private float length;

        Card(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setClickable(true);
            setWillNotDraw(false);
            setPadding(Style.dp(context, 40), Style.dp(context, 28), Style.dp(context, 40), Style.dp(context, 28));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            float u = Style.dp(getContext(), 1), in = u * 10, cut = u * 22;
            edge.rewind();
            edge.moveTo(in + cut, in);
            edge.lineTo(w - in - cut, in);
            edge.lineTo(w - in, h / 2f);
            edge.lineTo(w - in - cut, h - in);
            edge.lineTo(in + cut, h - in);
            edge.lineTo(in, h / 2f);
            edge.close();
            length = new PathMeasure(edge, false).getLength();
            cache = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(cache);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new LinearGradient(0, 0, w, h, new int[]{0xF2231A4A, 0xF22A1530, 0xF25A1420}, null, Shader.TileMode.CLAMP));
            c.drawPath(edge, p);
            p.setShader(null);
            c.save();
            c.clipPath(edge);
            Style.stroke(p, 0x22FF8A7A, u);
            c.drawLines(Native.honeycomb(w, h, u * 14), p);
            c.restore();
            Style.stroke(p, 0x99FF3B30, u * 5);
            p.setMaskFilter(new BlurMaskFilter(u * 7, BlurMaskFilter.Blur.NORMAL));
            c.drawPath(edge, p);
            p.setMaskFilter(null);
            Style.stroke(p, RED, u * 1.6f);
            c.drawPath(edge, p);
            Style.stroke(p, PALE, u * 2);
            for (float x : new float[]{u * 3, w - u * 3})
                for (float y : new float[]{u * 3, h - u * 3}) {
                    c.drawLine(x, y, x < w / 2f ? x + u * 18 : x - u * 18, y, p);
                    c.drawLine(x, y, x, y < h / 2f ? y + u * 18 : y - u * 18, p);
                }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (cache == null) return;
            canvas.drawBitmap(cache, 0, 0, null);
            Style.stroke(paint, Style.WHITE, Style.dp(getContext(), 2));
            paint.setPathEffect(new DashPathEffect(new float[]{length * .08f, length * .42f}, -length * motion.at(2400)));
            canvas.drawPath(edge, paint);
            paint.setPathEffect(null);
        }
    }

    public static void show(Context context, Runnable accept) {
        dismiss();
        open = new HellDialog(context.getApplicationContext(), accept);
        Overlay.add(open, Overlay.fullscreen(Overlay.params(-1, -1, Gravity.CENTER)));
        if (open.animate) {
            open.card.setScaleY(0.04f);
            open.card.animate().scaleY(1).setStartDelay(90).setDuration(180);
        }
        open.motion.play(open.animate);
    }

    public static void dismiss() {
        if (open == null) return;
        open.motion.play(false);
        Overlay.remove(open);
        open = null;
    }
}
