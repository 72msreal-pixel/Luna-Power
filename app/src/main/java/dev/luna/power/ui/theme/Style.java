package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

public final class Style {
    public static final int ACCENT = 0xFF00E5FF, HOT = 0xFFFF2E63, BACK = 0xEE0B0F1A, CARD = 0xFF161C2C;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable box(Context context, int fill, int line) {
        GradientDrawable box = new GradientDrawable();
        box.setColor(fill);
        box.setStroke(dp(context, 1), line);
        box.setCornerRadii(new float[]{dp(context, 18), dp(context, 18), 0, 0, dp(context, 18), dp(context, 18), 0, 0});
        return box;
    }

    public static TextView text(Context context, String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        view.setPadding(0, dp(context, 4), 0, dp(context, 4));
        return view;
    }
}
