package dev.luna.power.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

public final class Glass {
    public static final int ACCENT = 0xFFFFC928;
    public static final int CARD = 0xE60E0F11;
    public static final int ITEM = 0xD9232427;
    public static final int EDGE = 0x24FFFFFF;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable shape(Context context, int radius, int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(context, radius));
        shape.setStroke(dp(context, 1), EDGE);
        return shape;
    }
}
