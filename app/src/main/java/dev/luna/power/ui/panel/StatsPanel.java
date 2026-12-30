package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.PowerManager;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.root.Shell;
import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Gauge;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private static final String[] TABS = {"Máy", "Game"};
    private static boolean rooted = true;
    private static int tab;

    private final LineChart ram;
    private final ModePanel modes;
    private final ImageView net;
    private final TextView[] tabs = new TextView[TABS.length];
    private final View[] pages;
    private final GamePage game;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            if (getContext().getSystemService(PowerManager.class).isInteractive()) sample();
            postDelayed(this, 1000);
        }
    };
    private int ticks;

    public StatsPanel(Context context, ModePanel modes, Runnable hide, Runnable exit, Runnable pick, int width) {
        super(context, "GPU", "MHz", true, width);
        this.modes = modes;
        button(R.drawable.hide, "Ẩn bảng", hide);
        button(R.drawable.leave, "Tắt bong bóng", exit);
        cards.getLayoutParams().width = Style.dp(context, 146);
        LinearLayout bar = new LinearLayout(context);
        int inset = Style.dp(context, 2);
        bar.setPadding(inset, inset, inset, inset);
        bar.setBackground(Style.glass(context, false));
        LayoutParams top = new LayoutParams(-1, -2);
        top.bottomMargin = Style.dp(context, 10);
        cards.addView(bar, top);

        FrameLayout stack = new FrameLayout(context);
        cards.addView(stack, new LayoutParams(-1, -2));
        LinearLayout device = Style.column(context);
        stack.addView(device, -1, -2);
        game = new GamePage(context, this, pick);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(game);
        stack.addView(scroll, -1, -2);
        pages = new View[]{device, scroll};

        ram = new LineChart(context);
        LayoutParams chart = new LayoutParams(-1, Style.dp(context, 100));
        chart.bottomMargin = Style.dp(context, 8);
        device.addView(ram, chart);
        LinearLayout actions = new LinearLayout(context);
        device.addView(actions, new LayoutParams(-1, -2));
        tile(actions, "Dọn RAM", R.drawable.clean, 56, 36, () -> run("ram", this::sample));
        net = tile(actions, "Tăng mạng", R.drawable.wifi, 56, 36, () -> run("net", this::highlight));

        for (int index = 0; index < TABS.length; index++) {
            int page = index;
            tabs[index] = Style.text(context, TABS[index], 12, Style.WHITE);
            tabs[index].setGravity(Gravity.CENTER);
            Style.pressable(tabs[index], () -> {
                select(page);
                game.refresh();
            });
            bar.addView(tabs[index], new LayoutParams(0, Style.dp(context, 28), 1));
        }
        select(tab);
    }

    public void refresh() {
        game.refresh();
    }

    private void select(int page) {
        tab = page;
        for (int index = 0; index < pages.length; index++) {
            boolean active = index == page;
            pages[index].setVisibility(active ? VISIBLE : INVISIBLE);
            tabs[index].setBackground(active ? Style.glass(getContext(), true) : null);
            tabs[index].setTextColor(active ? Style.WHITE : 0xAAFFFFFF);
        }
    }

    private void button(int image, String label, Runnable action) {
        LayoutParams params = new LayoutParams(Style.dp(getContext(), 40), -1);
        params.leftMargin = Style.dp(getContext(), 8);
        header.addView(Style.icon(getContext(), image, label, action), params);
    }

    private void highlight() {
        Shell.perf("netstate", state -> net.setBackground(Style.glass(getContext(), state.equals("on"))));
    }

    private void status() {
        Intent battery = getContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) return;
        label(modes.status[0], String.format("%tR", System.currentTimeMillis()));
        label(modes.status[1], battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) + "%");
        label(modes.status[2], String.format("%.1f°C", battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f));
    }

    private static void label(TextView view, String value) {
        if (!value.contentEquals(view.getText())) view.setText(value);
    }

    private void sample() {
        status();
        ram.update();
        long cpu = Native.cpu(), graphics = Native.gpu();
        boolean hasCpu = show(modes.gauge, Native.now(cpu), Native.max(cpu), true);
        boolean hasGpu = show(gauge, Native.now(graphics), Native.max(graphics), false);
        if (hasCpu && hasGpu || !rooted || ticks++ % 3 != 0) return;
        Shell.perf("stats", output -> {
            rooted = output.matches("\\d+ \\d+ \\d+ \\d+");
            if (!rooted) return;
            String[] parts = output.split(" ");
            if (!hasCpu) show(modes.gauge, Long.parseLong(parts[0]) / 1000, Long.parseLong(parts[1]) / 1000, true);
            if (!hasGpu) show(gauge, Long.parseLong(parts[2]) / 1000000, Long.parseLong(parts[3]) / 1000000, false);
        });
    }

    private static boolean show(Gauge target, long now, long max, boolean giga) {
        if (max <= 0) return false;
        if (now > 0)
            target.show(giga ? String.format("%.2f", now / 1000f) : String.valueOf(now), (float) now / max);
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        highlight();
        post(monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }
}
