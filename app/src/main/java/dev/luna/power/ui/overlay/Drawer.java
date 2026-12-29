package dev.luna.power.ui.overlay;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ScrollView;

import dev.luna.power.ui.theme.Style;

public class Drawer {
    private final WindowManager windows;
    private final ScrollView frame;
    private final int width, side;

    public Drawer(Context context, View content, int side) {
        windows = context.getSystemService(WindowManager.class);
        width = Math.min(Style.dp(context, 220), context.getResources().getDisplayMetrics().widthPixels / 2);
        this.side = side;
        frame = new ScrollView(context);
        frame.addView(content);
    }

    public void open() {
        frame.animate().cancel();
        if (!frame.isAttachedToWindow()) {
            frame.setTranslationX(hidden());
            windows.addView(frame, Overlay.params(width, -2, side | Gravity.CENTER_VERTICAL));
        }
        frame.animate().translationX(0).setDuration(220).withEndAction(null);
    }

    public void close() {
        frame.animate().translationX(hidden()).setDuration(180).withEndAction(this::remove);
    }

    public void remove() {
        if (frame.isAttachedToWindow()) windows.removeView(frame);
    }

    private int hidden() {
        return side == Gravity.START ? -width : width;
    }
}
