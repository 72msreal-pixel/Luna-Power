package dev.luna.power.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

public class Toggle extends FrameLayout {
    private final View thumb;

    public Toggle(Context context) {
        super(context);
        thumb = new View(context);
        thumb.setBackground(Glass.shape(context, 8, 0xFFFFFFFF));
        LayoutParams params = new LayoutParams(Glass.dp(context, 22), Glass.dp(context, 16));
        params.setMargins(Glass.dp(context, 3), Glass.dp(context, 3), 0, 0);
        addView(thumb, params);
        set(false);
    }

    public void set(boolean on) {
        setBackground(Glass.shape(getContext(), 11, on ? Glass.ACCENT : 0xFF4A4B4F));
        thumb.animate().translationX(on ? Glass.dp(getContext(), 14) : 0).setDuration(180);
    }
}
