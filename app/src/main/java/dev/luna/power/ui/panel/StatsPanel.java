package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.root.Shell;
import dev.luna.power.core.stats.Native;
import dev.luna.power.core.stats.Thermal;
import dev.luna.power.ui.anim.Ticker;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Gauge;
import dev.luna.power.ui.widget.LineChart;
import dev.luna.power.ui.widget.Tabs;

public class StatsPanel extends Panel {
    private static final String[] TABS = {"Máy", "Game"};
    private static boolean rooted = true;
    private static int tab;

    private final LineChart ram;
    private final ModePanel modes;
    private final ImageView net;
    private final GamePage game;
    private final Ticker monitor = new Ticker(this, 1000, this::sample);
    private int ticks;

    public StatsPanel(Context context, ModePanel modes, Runnable hide, Runnable exit, Runnable pick, int width) {
        super(context, "GPU", "MHz", true, width);
        this.modes = modes;
        button(R.drawable.hide, "Ẩn bảng", hide);
        button(R.drawable.leave, "Tắt bong bóng", exit);
        cards.getLayoutParams().width = Style.dp(context, 146);
        LinearLayout device = Style.column(context);
        game = new GamePage(context, this, pick);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(game);
        cards.addView(new Tabs(context, TABS, tab, page -> tab = page, device, scroll), -1, -2);

        ram = new LineChart(context);
        LayoutParams chart = new LayoutParams(-1, Style.dp(context, 100));
        chart.bottomMargin = Style.dp(context, 8);
        device.addView(ram, chart);
        LinearLayout actions = row(device);
        tile(actions, "Dọn RAM", R.drawable.clean, 56, 36, () -> run("ram", this::sample));
        net = tile(actions, "Tăng mạng", R.drawable.wifi, 56, 36, () -> run("net", this::highlight));
    }

    public void refresh() {
        game.refresh();
    }

    public void picking(boolean on) {
        game.picking(on);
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
        Intent battery = Thermal.battery(getContext());
        if (battery == null) return;
        label(modes.status[0], String.format("%tR", System.currentTimeMillis()));
        label(modes.status[1], battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) + "%");
        label(modes.status[2], Thermal.format(Thermal.celsius(battery)));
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
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) highlight();
        monitor.play(visible);
    }
}
