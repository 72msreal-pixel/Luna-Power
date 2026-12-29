package dev.luna.power.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

public final class Glass {
    public static final int PANEL = 0xE6121420;
    public static final int TILE = 0x1FFFFFFF;
    public static final int ACCENT = 0xFF9B4DFF;
    public static final int EDGE = 0x33FFFFFF;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable shape(Context context, int radius, int fill, int edge) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(context, radius));
        shape.setStroke(dp(context, 1), edge);
        return shape;
    }
}
