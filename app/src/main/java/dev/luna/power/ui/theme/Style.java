package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Style {
    public static final int TEAL = 0xFF9FE8FF, WHITE = 0xFFFFFFFF;
    public static final int[] ACCENT = {0xE68F7BFF, 0xCC1B8FB5};
    private static final int[] IDLE = {0x33FFFFFF, 0x12FFFFFF};
    private static final int[] SOLID = {0xFF3A455A, 0xFF2B3F52};
    private static final OvershootInterpolator BOUNCE = new OvershootInterpolator(3);

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static void fill(Paint paint, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    public static void stroke(Paint paint, int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(width);
    }

    public static GradientDrawable glass(Context context, boolean active) {
        int corner = dp(context, 6), edge = dp(context, 1);
        GradientDrawable shape = active ? new Gloss(ACCENT, edge * 2, corner)
            : new GradientDrawable(GradientDrawable.Orientation.TL_BR, IDLE);
        shape.setCornerRadius(corner);
        shape.setStroke(edge, active ? WHITE : 0x55FFFFFF);
        return shape;
    }

    public static GradientDrawable popup(Context context) {
        GradientDrawable shape = glass(context, false);
        shape.setColors(SOLID);
        return shape;
    }

    public static TextView text(Context context, String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    public static TextView caption(Context context, String value, int size) {
        TextView view = text(context, value, size, TEAL);
        view.setLetterSpacing(0.08f);
        return view;
    }

    public static LinearLayout column(Context context) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    public static ImageView image(Context context, int resource) {
        ImageView view = new ImageView(context);
        view.setImageResource(resource);
        return view;
    }

    public static ImageView icon(Context context, int resource, String label, Runnable action) {
        ImageView view = image(context, resource);
        view.setContentDescription(label);
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(glass(context, false));
        pressable(view, action);
        return view;
    }

    public static void spring(View view, float scale, int duration) {
        view.animate().scaleX(scale).scaleY(scale).setDuration(duration).setInterpolator(BOUNCE);
    }

    public static void pressable(View view, Runnable action) {
        view.setOnClickListener(clicked -> {
            view.setScaleX(0.88f);
            view.setScaleY(0.88f);
            spring(view, 1, 250);
            action.run();
        });
    }
}
