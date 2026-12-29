package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.core.Memory;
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
    private final Memory memory = new Memory();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable recorder = new Runnable() {
        @Override
        public void run() {
            memory.sample(BubbleService.this);
            handler.postDelayed(this, 1000);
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
        recorder.run();
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(recorder);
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
        if (drawers == null) open();
        else hide();
    }

    private void hide() {
        for (Drawer drawer : drawers) drawer.close();
        drawers = null;
    }

    private void open() {
        DisplayMetrics screen = new DisplayMetrics();
        windows.getDefaultDisplay().getRealMetrics(screen);
        boolean wide = screen.widthPixels > screen.heightPixels;
        int width = wide ? screen.widthPixels * 38 / 100 : screen.widthPixels;
        int height = wide ? -1 : screen.heightPixels / 2;
        ModePanel modes = new ModePanel(this, width);
        StatsPanel stats = new StatsPanel(this, modes, this::hide, () -> {
            Shell.perf("drop", output -> {});
            stopSelf();
        }, width, memory);
        drawers = new Drawer[]{
            new Drawer(this, modes, width, height, Gravity.START | Gravity.TOP),
            new Drawer(this, stats, width, height, Gravity.END | Gravity.BOTTOM),
        };
        for (Drawer drawer : drawers) drawer.open();
        windows.removeView(bubble);
        windows.addView(bubble, place);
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
        open();
    }
}
