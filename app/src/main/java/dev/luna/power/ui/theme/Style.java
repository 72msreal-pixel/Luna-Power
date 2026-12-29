package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

public final class Style {
    public static final int PURPLE = 0xFF8F7BFF, TEAL = 0xFF9FE8FF, WHITE = 0xFFFFFFFF;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable glass(Context context, boolean active) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            active ? new int[]{0xE68F7BFF, 0xCC1B8FB5} : new int[]{0x33FFFFFF, 0x12FFFFFF});
        shape.setCornerRadius(dp(context, 14));
        shape.setStroke(dp(context, 1), active ? WHITE : 0x55FFFFFF);
        return shape;
    }

    public static TextView text(Context context, String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }
}
