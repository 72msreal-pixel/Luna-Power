package dev.luna.power.ui.overlay;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

public class Drawer {
    private final FrameLayout frame;
    private final int width, height, gravity;

    public Drawer(Context context, View content, int width, int height, int gravity) {
        this.width = width;
        this.height = height;
        this.gravity = gravity;
        frame = new FrameLayout(context);
        frame.addView(content, -1, -1);
        frame.setVisibility(View.GONE);
    }

    public View view() {
        return frame;
    }

    public void attach() {
        if (frame.getParent() == null)
            Overlay.add(frame, Overlay.fullscreen(Overlay.params(width, height, gravity)));
    }

    public void open() {
        attach();
        frame.animate().cancel();
        if (frame.getVisibility() != View.VISIBLE) frame.setTranslationX(hidden());
        frame.setVisibility(View.VISIBLE);
        frame.animate().translationX(0).setDuration(220).withEndAction(null);
    }

    public void close() {
        close(null);
    }

    public void close(Runnable then) {
        frame.animate().translationX(hidden()).setDuration(180).withEndAction(() -> {
            frame.setVisibility(View.GONE);
            if (then != null) then.run();
        });
    }

    public void remove() {
        frame.animate().cancel();
        if (frame.getParent() != null) Overlay.remove(frame);
    }

    private int hidden() {
        return (gravity & Gravity.END) == Gravity.END ? width : -width;
    }
}
