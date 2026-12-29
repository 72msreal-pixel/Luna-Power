package dev.luna.power.ui;

import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.OverScroller;

public class Drag implements View.OnTouchListener {
    private final WindowManager windows;
    private final View target;
    private final WindowManager.LayoutParams params;
    private final Runnable tap;
    private final boolean lively;
    private final OverScroller scroller;
    private final int slop;

    private VelocityTracker tracker;
    private float downX, downY;
    private int startX, startY;
    private boolean dragged;

    public Drag(WindowManager windows, View target, WindowManager.LayoutParams params, boolean lively, Runnable tap) {
        this.windows = windows;
        this.target = target;
        this.params = params;
        this.lively = lively;
        this.tap = tap;
        scroller = new OverScroller(target.getContext());
        scroller.setFriction(ViewConfiguration.getScrollFriction() * 1.5f);
        slop = ViewConfiguration.get(target.getContext()).getScaledTouchSlop();
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                scroller.forceFinished(true);
                tracker = VelocityTracker.obtain();
                track(event);
                downX = event.getRawX();
                downY = event.getRawY();
                startX = params.x;
                startY = params.y;
                dragged = false;
                press(0.85f);
                break;
            case MotionEvent.ACTION_MOVE:
                track(event);
                dragged |= Math.hypot(dx, dy) > slop;
                if (dragged) move(startX + (int) dx, startY + (int) dy);
                break;
            case MotionEvent.ACTION_UP:
                track(event);
                if (!dragged && tap != null) tap.run();
                else if (dragged && lively) fling();
            case MotionEvent.ACTION_CANCEL:
                press(1);
                tracker.recycle();
                break;
        }
        return true;
    }

    private void track(MotionEvent event) {
        MotionEvent screen = MotionEvent.obtain(event);
        screen.setLocation(event.getRawX(), event.getRawY());
        tracker.addMovement(screen);
        screen.recycle();
    }

    private void press(float scale) {
        if (lively) target.animate().scaleX(scale).scaleY(scale).setDuration(150);
    }

    private int maxX() {
        DisplayMetrics screen = target.getResources().getDisplayMetrics();
        return Math.max(0, screen.widthPixels - target.getWidth());
    }

    private int maxY() {
        DisplayMetrics screen = target.getResources().getDisplayMetrics();
        return Math.max(0, screen.heightPixels - target.getHeight());
    }

    private void move(int x, int y) {
        if (!target.isAttachedToWindow()) return;
        params.x = Math.max(0, Math.min(x, maxX()));
        params.y = Math.max(0, Math.min(y, maxY()));
        windows.updateViewLayout(target, params);
    }

    private void fling() {
        tracker.computeCurrentVelocity(1000);
        scroller.fling(params.x, params.y, (int) tracker.getXVelocity(), (int) tracker.getYVelocity(),
            0, maxX(), 0, maxY());
        target.postOnAnimation(this::glide);
    }

    private void glide() {
        if (!target.isAttachedToWindow() || !scroller.computeScrollOffset()) return;
        move(scroller.getCurrX(), scroller.getCurrY());
        target.postOnAnimation(this::glide);
    }
}
