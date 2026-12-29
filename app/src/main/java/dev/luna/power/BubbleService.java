package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.ImageView;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.overlay.Drawer;
import dev.luna.power.ui.overlay.Overlay;
import dev.luna.power.ui.panel.ModePanel;
import dev.luna.power.ui.panel.StatsPanel;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.DragTouch;

public class BubbleService extends Service {
    private WindowManager windows;
    private ImageView bubble;
    private Drawer[] drawers;
    private boolean open;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windows = getSystemService(WindowManager.class);
        getSystemService(NotificationManager.class)
            .createNotificationChannel(new NotificationChannel("bubble", "Bong bóng", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "bubble")
            .setSmallIcon(R.drawable.wifi)
            .setContentTitle("Luna Power đang chạy")
            .build());
        Shell.perf("keep", output -> {});
        drawers = new Drawer[]{
            new Drawer(this, new ModePanel(this, () -> {
                Shell.perf("drop", output -> {});
                stopSelf();
            }), Gravity.START),
            new Drawer(this, new StatsPanel(this), Gravity.END),
        };
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        for (Drawer drawer : drawers) drawer.remove();
        windows.removeView(bubble);
        super.onDestroy();
    }

    private void showBubble() {
        bubble = new ImageView(this);
        bubble.setImageResource(R.drawable.wifi);
        bubble.setBackground(Style.box(this, Style.BACK, Style.ACCENT));
        int pad = Style.dp(this, 10), size = Style.dp(this, 48);
        bubble.setPadding(pad, pad, pad, pad);
        WindowManager.LayoutParams params = Overlay.params(size, size, Gravity.TOP | Gravity.START);
        params.y = Style.dp(this, 40);
        bubble.setOnTouchListener(new DragTouch(windows, params, this::toggle));
        windows.addView(bubble, params);
    }

    private void toggle() {
        open = !open;
        for (Drawer drawer : drawers) {
            if (open) drawer.open();
            else drawer.close();
        }
    }
}
