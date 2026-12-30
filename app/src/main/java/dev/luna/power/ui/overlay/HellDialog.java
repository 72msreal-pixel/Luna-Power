package dev.luna.power.ui.overlay;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import dev.luna.power.R;
import dev.luna.power.ui.anim.Loop;
import dev.luna.power.ui.theme.Style;

public final class HellDialog extends FrameLayout {
    private static final int VIOLET = 0xFF8F7BFF, EMBER = 0xFFFF5C45;
    private static HellDialog open;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix spin = new Matrix();
    private final Loop motion = new Loop(this::tick);
    private final LinearLayout card;
    private final ImageView flame;

    private HellDialog(Context context, Runnable accept) {
        super(context);
        setWillNotDraw(false);
        setBackgroundColor(0xCC0B1020);
        setOnClickListener(v -> dismiss());
        card = new LinearLayout(context) {
            @Override
            protected void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                float x = getWidth() / 2f, y = getHeight() / 2f, line = Style.dp(getContext(), 2);
                SweepGradient glow = new SweepGradient(x, y, new int[]{VIOLET, Style.TEAL, VIOLET, EMBER, VIOLET}, null);
                spin.setRotate(motion.at(3000) * 360, x, y);
                glow.setLocalMatrix(spin);
                Style.stroke(paint, Color.WHITE, line);
                paint.setShader(glow);
                canvas.drawRoundRect(line, line, getWidth() - line, getHeight() - line, line * 8, line * 8, paint);
                paint.setShader(null);
            }
        };
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setClickable(true);
        int pad = Style.dp(context, 20);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable back = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xF53A455A, 0xF5161D33});
        back.setCornerRadius(Style.dp(context, 16));
        card.setBackground(back);
        flame = Style.image(context, R.drawable.fire);
        flame.setColorFilter(EMBER);
        card.addView(flame, Style.dp(context, 48), Style.dp(context, 48));
        TextView title = Style.text(context, "Vào địa ngục?", 22, Style.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title, -2, -2);
        TextView warn = Style.text(context, "Tắt chống nóng phần mềm và ép xung tối đa. Máy có thể rất nóng, đơ hoặc hại pin, đừng vừa sạc vừa chơi. Pin chạm 50°C sẽ tự về Cân bằng.", 12, Style.TEAL);
        warn.setGravity(Gravity.CENTER);
        warn.setPadding(0, pad / 2, 0, pad);
        card.addView(warn, -1, -2);
        LinearLayout row = new LinearLayout(context);
        card.addView(row, -1, -2);
        button(row, "Không", Style.glass(context, false), HellDialog::dismiss);
        GradientDrawable hot = Style.glass(context, true);
        hot.setColors(new int[]{VIOLET, EMBER});
        button(row, "Tiếp tục", hot, () -> {
            dismiss();
            accept.run();
        });
        addView(card, new LayoutParams(Style.dp(context, 300), -2, Gravity.CENTER));
    }

    private void button(LinearLayout row, String label, GradientDrawable back, Runnable action) {
        TextView view = Style.text(getContext(), label, 14, Style.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setBackground(back);
        Style.pressable(view, action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, Style.dp(getContext(), 44), 1);
        int gap = Style.dp(getContext(), 4);
        params.setMargins(gap, 0, gap, 0);
        row.addView(view, params);
    }

    private void tick() {
        float beat = 1 + 0.1f * (float) Math.sin(motion.at(900) * 2 * Math.PI);
        flame.setScaleX(beat);
        flame.setScaleY(beat);
        card.invalidate();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (int i = 0; i < 40; i++) {
            float up = (motion.at(2200 + i * 97 % 1800) + i * 0.37f) % 1;
            float x = i * 0.618f % 1 * getWidth() + (float) Math.sin(up * 6.28f + i) * Style.dp(getContext(), 14);
            Style.fill(paint, i % 3 == 0 ? Style.TEAL : i % 3 == 1 ? VIOLET : EMBER);
            paint.setAlpha((int) (220 * (1 - up)));
            canvas.drawCircle(x, getHeight() * (1 - up), Style.dp(getContext(), 1 + i % 3), paint);
        }
        paint.setAlpha(255);
    }

    public static void show(Context context, Runnable accept) {
        dismiss();
        open = new HellDialog(context.getApplicationContext(), accept);
        Overlay.add(open, Overlay.fullscreen(Overlay.params(-1, -1, Gravity.CENTER)));
        open.card.setScaleX(0.8f);
        open.card.setScaleY(0.8f);
        Style.spring(open.card, 1, 300);
        open.motion.play(ValueAnimator.areAnimatorsEnabled());
    }

    public static void dismiss() {
        if (open == null) return;
        open.motion.play(false);
        Overlay.remove(open);
        open = null;
    }
}
