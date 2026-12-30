package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.overlay.DragTouch;
import dev.luna.power.ui.overlay.Drawer;
import dev.luna.power.ui.overlay.HellDialog;
import dev.luna.power.ui.overlay.Overlay;
import dev.luna.power.ui.panel.AppPicker;
import dev.luna.power.ui.panel.ModePanel;
import dev.luna.power.ui.panel.StatsPanel;
import dev.luna.power.ui.theme.HeatTint;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.BubbleView;

public class BubbleService extends Service {
    private BubbleView bubble;
    private WindowManager.LayoutParams place;
    private Drawer[] drawers;
    private Drawer apps;
    private AppPicker picker;
    private StatsPanel stats;
    private boolean shown, picking;
    private final HeatTint tint = new HeatTint();

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        getSystemService(NotificationManager.class)
            .createNotificationChannel(new NotificationChannel("bubble", "Bong bóng", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "bubble")
            .setSmallIcon(R.drawable.wifi)
            .setContentTitle("Luna Power đang chạy")
            .build());
        Shell.perf("keep");
        bubble = new BubbleView(this);
        int size = Style.dp(this, 72);
        place = Overlay.params(size, size, Gravity.TOP | Gravity.START);
        place.y = Style.dp(this, 120);
        bubble.setOnTouchListener(new DragTouch(place, this::toggle));
        build();
        Overlay.add(bubble, place);
        Shell.perf("current", mode -> tint.to("hell".equals(mode)));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        bubble.play(false);
        clear();
        Overlay.remove(bubble);
        super.onDestroy();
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
        mark(false);
    }

    private void open() {
        for (Drawer drawer : drawers) drawer.open();
        shown = true;
        bubble.play(true);
    }

    private void clear() {
        HellDialog.dismiss();
        for (Drawer drawer : drawers) drawer.remove();
        apps.remove();
        picking = false;
    }

    private void pick() {
        boolean on = !picking;
        mark(on);
        (on ? drawers[0] : apps).close(() -> {
            if (on != picking) return;
            if (on) {
                apps.open();
                picker.open();
            } else {
                drawers[0].open();
                stats.refresh();
            }
        });
    }

    private void mark(boolean on) {
        picking = on;
        stats.picking(on);
    }

    private void build() {
        DisplayMetrics screen = new DisplayMetrics();
        getSystemService(WindowManager.class).getDefaultDisplay().getRealMetrics(screen);
        boolean wide = screen.widthPixels > screen.heightPixels;
        int width = screen.widthPixels * (wide ? 38 : 92) / 100;
        int height = wide ? -1 : Math.max(screen.heightPixels * 40 / 100, Style.dp(this, 350));
        ModePanel modes = new ModePanel(this, width);
        stats = new StatsPanel(this, modes, this::hide, () -> {
            Shell.perf("drop");
            stopSelf();
        }, this::pick, width);
        modes.tint = tint;
        int space = wide ? screen.widthPixels - width : screen.widthPixels;
        picker = new AppPicker(this, space);
        apps = new Drawer(this, picker, space, wide ? -1 : screen.heightPixels - height, Gravity.START | Gravity.TOP);
        drawers = new Drawer[]{
            new Drawer(this, modes, width, height, Gravity.START | Gravity.TOP),
            new Drawer(this, stats, width, height, Gravity.END | Gravity.BOTTOM),
        };
        for (Drawer drawer : drawers) drawer.attach();
        tint.targets(drawers[0].view(), drawers[1].view(), bubble, picker.titles[0], picker.titles[1]);
    }

    @Override
    public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        DisplayMetrics screen = getResources().getDisplayMetrics();
        place.x = place.x > 0 ? screen.widthPixels - place.width : 0;
        place.y = Math.min(place.y, screen.heightPixels - place.height);
        Overlay.remove(bubble);
        clear();
        build();
        Overlay.add(bubble, place);
        if (shown) open();
    }
}
