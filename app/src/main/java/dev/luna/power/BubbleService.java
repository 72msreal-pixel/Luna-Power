package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.core.loop.Loop;
import dev.luna.power.core.root.Shell;
import dev.luna.power.core.stats.Memory;
import dev.luna.power.ui.overlay.DragTouch;
import dev.luna.power.ui.overlay.Drawer;
import dev.luna.power.ui.overlay.Overlay;
import dev.luna.power.ui.panel.AppPicker;
import dev.luna.power.ui.panel.ModePanel;
import dev.luna.power.ui.panel.StatsPanel;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.BubbleView;

public class BubbleService extends Service {
    private WindowManager windows;
    private BubbleView bubble;
    private WindowManager.LayoutParams place;
    private Drawer[] drawers;
    private Drawer apps;
    private AppPicker picker;
    private StatsPanel stats;
    private boolean shown;
    private final Memory memory = new Memory();
    private final BroadcastReceiver power = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Loop.pause(Intent.ACTION_SCREEN_OFF.equals(intent.getAction()));
        }
    };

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
        IntentFilter screen = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        screen.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(power, screen);
        Loop.pause(false);
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(power);
        Loop.pause(false);
        if (drawers != null)
            for (Drawer drawer : drawers) drawer.remove();
        if (apps != null) apps.remove();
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
        if (shown) hide();
        else open();
    }

    private void hide() {
        shown = false;
        bubble.play(false);
        for (Drawer drawer : drawers) drawer.close();
        apps.close();
    }

    private void open() {
        if (drawers == null) drawers = build();
        for (Drawer drawer : drawers) drawer.open();
        raise();
        shown = true;
        bubble.play(true);
    }

    private void raise() {
        windows.removeView(bubble);
        windows.addView(bubble, place);
    }

    private void pick() {
        drawers[0].close(() -> {
            apps.open();
            picker.open();
        });
    }

    private void back() {
        apps.close(() -> {
            drawers[0].open();
            raise();
            stats.refresh();
        });
    }

    private Drawer[] build() {
        DisplayMetrics screen = new DisplayMetrics();
        windows.getDefaultDisplay().getRealMetrics(screen);
        boolean wide = screen.widthPixels > screen.heightPixels;
        int width = screen.widthPixels * (wide ? 38 : 92) / 100;
        int height = wide ? -1 : Math.max(screen.heightPixels * 40 / 100, Style.dp(this, 350));
        ModePanel modes = new ModePanel(this, width);
        stats = new StatsPanel(this, modes, this::hide, () -> {
            Shell.perf("drop", output -> {});
            stopSelf();
        }, this::pick, width, memory);
        int space = wide ? screen.widthPixels - width : screen.widthPixels;
        picker = new AppPicker(this, space, this::back);
        apps = new Drawer(this, picker, space, wide ? -1 : screen.heightPixels - height, Gravity.START | Gravity.TOP);
        return new Drawer[]{
            new Drawer(this, modes, width, height, Gravity.START | Gravity.TOP),
            new Drawer(this, stats, width, height, Gravity.END | Gravity.BOTTOM),
        };
    }

    @Override
    public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        DisplayMetrics screen = getResources().getDisplayMetrics();
        place.x = place.x > 0 ? screen.widthPixels - place.width : 0;
        place.y = Math.min(place.y, screen.heightPixels - place.height);
        windows.updateViewLayout(bubble, place);
        if (drawers == null) return;
        for (Drawer drawer : drawers) drawer.remove();
        apps.remove();
        drawers = null;
        if (shown) open();
    }
}
