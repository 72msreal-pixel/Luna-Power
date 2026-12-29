package dev.luna.power.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

public final class Glass {
    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable shape(Context context, int radius, int top, int bottom) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{top, bottom});
        shape.setCornerRadius(dp(context, radius));
        shape.setStroke(dp(context, 1), 0x55FFFFFF);
        return shape;
    }
}
