package dev.luna.power.ui.overlay;

import android.content.Context;
import android.graphics.PixelFormat;
import android.view.WindowManager;

public final class Overlay {
    public static WindowManager.LayoutParams params(int width, int height, int gravity) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = gravity;
        return params;
    }
}
