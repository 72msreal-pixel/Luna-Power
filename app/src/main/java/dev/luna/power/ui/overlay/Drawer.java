package dev.luna.power.ui.overlay;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;


public class Drawer {
    private final WindowManager windows;
    private final FrameLayout frame;
    private final int width, height, gravity;

    public Drawer(Context context, View content, int width, int height, int gravity) {
        windows = context.getSystemService(WindowManager.class);
        this.width = width;
        this.height = height;
        this.gravity = gravity;
        frame = new FrameLayout(context);
        frame.addView(content, -1, -1);
    }

    public void open() {
        frame.animate().cancel();
        if (!frame.isAttachedToWindow()) {
            frame.setTranslationX(hidden());
            windows.addView(frame, Overlay.fullscreen(Overlay.params(width, height, gravity)));
        }
        frame.animate().translationX(0).setDuration(220).withEndAction(null);
    }

    public void close() {
        close(null);
    }

    public void close(Runnable then) {
        frame.animate().translationX(hidden()).setDuration(180).withEndAction(() -> {
            remove();
            if (then != null) then.run();
        });
    }

    public void remove() {
        if (frame.isAttachedToWindow()) windows.removeView(frame);
    }

    private int hidden() {
        return (gravity & Gravity.END) == Gravity.END ? width : -width;
    }
}
