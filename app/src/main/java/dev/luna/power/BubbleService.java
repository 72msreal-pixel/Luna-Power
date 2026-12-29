package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.core.KeepAlive;
import dev.luna.power.ui.BubbleView;
import dev.luna.power.ui.Drag;
import dev.luna.power.ui.GameMenu;
import dev.luna.power.ui.Glass;

public class BubbleService extends Service {
    private WindowManager windows;
    private BubbleView bubble;
    private GameMenu menu;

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
        KeepAlive.enable();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (menu != null) windows.removeView(menu);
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
        bubble.setOnTouchListener(new Drag(windows, bubble, params, this::toggleMenu));
        windows.addView(bubble, params);
    }

    private void toggleMenu() {
        if (menu != null) {
            GameMenu closing = menu;
            menu = null;
            closing.dismiss(() -> windows.removeView(closing));
            return;
        }
        menu = new GameMenu(this, this::toggleMenu, this::shutdown);
        WindowManager.LayoutParams params = window(-1, -1);
        params.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        windows.addView(menu, params);
    }

    private void shutdown() {
        KeepAlive.disable();
        stopSelf();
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
