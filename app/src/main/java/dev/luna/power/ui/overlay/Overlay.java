package dev.luna.power.ui.overlay;

import android.graphics.PixelFormat;
import android.os.Build;
import android.view.View;
import android.view.WindowManager;

public final class Overlay {
    public static void add(View view, WindowManager.LayoutParams params) {
        windows(view).addView(view, params);
    }

    public static void move(View view, WindowManager.LayoutParams params) {
        windows(view).updateViewLayout(view, params);
    }

    public static void remove(View view) {
        windows(view).removeView(view);
    }

    private static WindowManager windows(View view) {
        return view.getContext().getSystemService(WindowManager.class);
    }

    public static WindowManager.LayoutParams params(int width, int height, int gravity) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = gravity;
        return params;
    }

    public static WindowManager.LayoutParams fullscreen(WindowManager.LayoutParams params) {
        params.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        if (Build.VERSION.SDK_INT >= 30) {
            params.setFitInsetsTypes(0);
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        return params;
    }
}
