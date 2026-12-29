package dev.luna.power.ui.widget;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;

public class DragTouch implements View.OnTouchListener {
    private final WindowManager windows;
    private final WindowManager.LayoutParams params;
    private final Runnable click;
    private float downX, downY;
    private int startX, startY;
    private boolean dragged;

    public DragTouch(WindowManager windows, WindowManager.LayoutParams params, Runnable click) {
        this.windows = windows;
        this.params = params;
        this.click = click;
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getRawX();
                downY = event.getRawY();
                startX = params.x;
                startY = params.y;
                dragged = false;
                break;
            case MotionEvent.ACTION_MOVE:
                dragged |= Math.hypot(dx, dy) > ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                if (!dragged) break;
                params.x = startX + (int) dx;
                params.y = startY + (int) dy;
                windows.updateViewLayout(view, params);
                break;
            case MotionEvent.ACTION_UP:
                if (!dragged) click.run();
                break;
        }
        return true;
    }
}
