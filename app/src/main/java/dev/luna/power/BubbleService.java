package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.ui.BubbleView;
import dev.luna.power.ui.Drag;
import dev.luna.power.ui.Glass;
import dev.luna.power.ui.PanelView;

public class BubbleService extends Service {
    private WindowManager windows;
    private BubbleView bubble;
    private PanelView panel;
    private WindowManager.LayoutParams panelPlace;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windows = getSystemService(WindowManager.class);
        startForeground(1, notice());
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (panel != null) windows.removeView(panel);
        windows.removeView(bubble);
        super.onDestroy();
    }

    private Notification notice() {
        getSystemService(NotificationManager.class)
            .createNotificationChannel(new NotificationChannel("bubble", "Bong bóng", NotificationManager.IMPORTANCE_LOW));
        return new Notification.Builder(this, "bubble")
            .setSmallIcon(R.drawable.wifi)
            .setContentTitle("Luna Power đang chạy")
            .build();
    }

    private void showBubble() {
        bubble = new BubbleView(this);
        int size = Glass.dp(this, 54);
        WindowManager.LayoutParams params = window(size, size);
        params.y = Glass.dp(this, 120);
        bubble.setOnTouchListener(new Drag(windows, bubble, params, true, this::togglePanel));
        windows.addView(bubble, params);
    }

    private void togglePanel() {
        if (panel != null) {
            PanelView closing = panel;
            panel = null;
            closing.animate().alpha(0).scaleX(0.92f).scaleY(0.92f).setDuration(130)
                .withEndAction(() -> windows.removeView(closing));
            return;
        }
        panel = new PanelView(this, () -> stopSelf());
        if (panelPlace == null) panelPlace = panelWindow();
        panel.setOnTouchListener(new Drag(windows, panel, panelPlace, false, null));
        panel.setAlpha(0);
        panel.setScaleX(0.92f);
        panel.setScaleY(0.92f);
        windows.addView(panel, panelPlace);
        panel.animate().alpha(1).scaleX(1).scaleY(1).setDuration(180);
    }

    private WindowManager.LayoutParams panelWindow() {
        DisplayMetrics screen = getResources().getDisplayMetrics();
        int width = Math.min(Glass.dp(this, 250), screen.widthPixels);
        WindowManager.LayoutParams params = window(width, WindowManager.LayoutParams.WRAP_CONTENT);
        params.x = (screen.widthPixels - width) / 2;
        params.y = screen.heightPixels / 5;
        if (Build.VERSION.SDK_INT >= 31) {
            params.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            params.setBlurBehindRadius(Glass.dp(this, 10));
        }
        return params;
    }

    private WindowManager.LayoutParams window(int width, int height) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        return params;
    }
}
