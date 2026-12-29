package dev.luna.power.ui;

import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;

public class Drag implements View.OnTouchListener {
    private final WindowManager windows;
    private final View window;
    private final WindowManager.LayoutParams params;
    private final Runnable click;
    private final boolean throwable;
    private final VelocityTracker tracker = VelocityTracker.obtain();
    private float downX, downY, x, y, speedX, speedY;
    private int startX, startY;
    private boolean dragged;
    private long last;

    private final Runnable glide = new Runnable() {
        @Override
        public void run() {
            long now = System.nanoTime();
            float step = Math.min((now - last) / 1e9f, 0.032f);
            last = now;
            float friction = (float) Math.exp(-2.6f * step);
            x += speedX * step;
            y += speedY * step;
            speedX *= friction;
            speedY *= friction;
            if (x < 0 || x > maxX()) speedX *= -0.7f;
            if (y < 0 || y > maxY()) speedY *= -0.7f;
            move(x, y);
            if (Math.hypot(speedX, speedY) > 40) window.postOnAnimation(this);
        }
    };

    public Drag(WindowManager windows, View window, WindowManager.LayoutParams params, Runnable click, boolean throwable) {
        this.windows = windows;
        this.window = window;
        this.params = params;
        this.click = click;
        this.throwable = throwable;
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        MotionEvent screen = MotionEvent.obtain(event);
        screen.setLocation(event.getRawX(), event.getRawY());
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                window.removeCallbacks(glide);
                tracker.clear();
                downX = screen.getX();
                downY = screen.getY();
                startX = params.x;
                startY = params.y;
                dragged = false;
                press(true);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = screen.getX() - downX, dy = screen.getY() - downY;
                dragged |= Math.hypot(dx, dy) > ViewConfiguration.get(window.getContext()).getScaledTouchSlop();
                if (dragged) move(startX + dx, startY + dy);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                press(false);
                if (dragged && throwable) release();
                else if (!dragged && click != null && event.getActionMasked() == MotionEvent.ACTION_UP) click.run();
                break;
        }
        tracker.addMovement(screen);
        screen.recycle();
        return true;
    }

    private void press(boolean down) {
        if (!throwable) return;
        float scale = down ? 0.82f : 1;
        window.animate().scaleX(scale).scaleY(scale).setDuration(140);
    }

    private void release() {
        tracker.computeCurrentVelocity(1000);
        speedX = tracker.getXVelocity();
        speedY = tracker.getYVelocity();
        x = params.x;
        y = params.y;
        last = System.nanoTime();
        window.postOnAnimation(glide);
    }

    private int maxX() {
        DisplayMetrics screen = window.getResources().getDisplayMetrics();
        return Math.max(0, screen.widthPixels - window.getWidth());
    }

    private int maxY() {
        DisplayMetrics screen = window.getResources().getDisplayMetrics();
        return Math.max(0, screen.heightPixels - window.getHeight());
    }

    private void move(float toX, float toY) {
        if (!window.isAttachedToWindow()) return;
        x = Math.max(0, Math.min(toX, maxX()));
        y = Math.max(0, Math.min(toY, maxY()));
        params.x = Math.round(x);
        params.y = Math.round(y);
        windows.updateViewLayout(window, params);
    }
}
