package dev.luna.power.ui.overlay;

import android.content.Context;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;

import dev.luna.power.ui.theme.Style;

public final class Notice {
    private static final Runnable HIDE = Notice::hide;
    private static TextView view;

    public static void show(Context context, String message) {
        hide();
        Context app = context.getApplicationContext();
        view = Style.text(app, message, 12, Style.WHITE);
        int pad = Style.dp(app, 12);
        view.setPadding(pad, pad / 2, pad, pad / 2);
        view.setBackground(Style.popup(app));
        WindowManager.LayoutParams params = Overlay.params(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.y = pad * 2;
        app.getSystemService(WindowManager.class).addView(view, params);
        view.postDelayed(HIDE, 2500);
    }

    private static void hide() {
        if (view == null) return;
        view.removeCallbacks(HIDE);
        view.getContext().getSystemService(WindowManager.class).removeView(view);
        view = null;
    }
}
