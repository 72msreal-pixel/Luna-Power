package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.loop.Loop;
import dev.luna.power.core.root.Shell;
import dev.luna.power.core.stats.Memory;
import dev.luna.power.core.stats.Native;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Gauge;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private static boolean rooted = true;

    private final LineChart ram;
    private final ModePanel modes;
    private final ImageView[] net = new ImageView[1];
    private final Runnable monitor = this::sample;
    private int ticks;

    public StatsPanel(Context context, ModePanel modes, Runnable hide, Runnable exit, int width, Memory memory) {
        super(context, "GPU", "MHz", true, width);
        this.modes = modes;
        button(R.drawable.hide, "Ẩn bảng", hide);
        button(R.drawable.leave, "Tắt bong bóng", exit);
        ram = new LineChart(context, memory);
        LayoutParams chart = new LayoutParams(-1, Style.dp(context, 100));
        chart.bottomMargin = Style.dp(context, 8);
        cards.addView(ram, chart);
        LinearLayout actions = row();
        tile(actions, "Dọn RAM", R.drawable.clean, 56, 36, () -> run("ram", this::sample));
        net[0] = tile(actions, "Tăng mạng", R.drawable.wifi, 56, 36, () -> run("net", this::highlight));
    }

    private void button(int image, String label, Runnable action) {
        LayoutParams params = new LayoutParams(Style.dp(getContext(), 40), -1);
        params.leftMargin = Style.dp(getContext(), 8);
        header.addView(icon(image, label, action), params);
    }

    private void highlight() {
        highlight("netstate", net, "on");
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
        Loop.every(Loop.SECOND, monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        Loop.stop(monitor);
        super.onDetachedFromWindow();
    }
}
