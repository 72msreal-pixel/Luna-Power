package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.overlay.Drawer;
import dev.luna.power.ui.overlay.Overlay;
import dev.luna.power.ui.panel.ModePanel;
import dev.luna.power.ui.panel.StatsPanel;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.BubbleView;
import dev.luna.power.ui.widget.DragTouch;

public class BubbleService extends Service {
    private WindowManager windows;
    private BubbleView bubble;
    private WindowManager.LayoutParams place;
    private Drawer[] drawers;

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
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (drawers != null)
            for (Drawer drawer : drawers) drawer.remove();
        windows.removeView(bubble);
        super.onDestroy();
    }

    private void showBubble() {
        bubble = new BubbleView(this);
        int size = Style.dp(this, 72);
        place = Overlay.params(size, size, Gravity.TOP | Gravity.START);
        place.y = Style.dp(this, 120);
        bubble.setOnTouchListener(new DragTouch(windows, place, this::toggle));
        windows.addView(bubble, place);
    }

    private void toggle() {
        if (drawers != null) {
            for (Drawer drawer : drawers) drawer.close();
            drawers = null;
            return;
        }
        drawers = new Drawer[]{
            new Drawer(this, new ModePanel(this, () -> {
                Shell.perf("drop", output -> {});
                stopSelf();
            }), Gravity.START),
            new Drawer(this, new StatsPanel(this), Gravity.END),
        };
        for (Drawer drawer : drawers) drawer.open();
        windows.removeView(bubble);
        windows.addView(bubble, place);
    }
}
