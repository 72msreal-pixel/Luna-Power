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
    private static final String[] SCALES = {"100", "80", "70", "60"};
    private static boolean rooted = true;

    private final LineChart ram;
    private final ModePanel modes;
    private final ImageView[] net = new ImageView[1];
    private final ImageView[] game = new ImageView[4];
    private final ImageView[] scales = new ImageView[SCALES.length];
    private final LinearLayout games, picker;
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

        games = new LinearLayout(context);
        addView(games, new LayoutParams(-1, -2));
        game[0] = tile(games, "Thêm game", R.drawable.game, 48, 32, () -> run("gameadd", this::games));
        game[1] = tile(games, "Giữ nền", R.drawable.lock, 48, 32, () -> run("gamekeep", this::games));
        game[2] = tile(games, "Dọn khi vào", R.drawable.clean, 48, 32, () -> run("gameclean", this::games));
        game[3] = tile(games, "Nét 100% ▾", R.drawable.screen, 48, 32, () -> pick(true));

        picker = new LinearLayout(context);
        picker.setVisibility(GONE);
        addView(picker, new LayoutParams(-1, -2));
        for (int index = 0; index < SCALES.length; index++) {
            String scale = SCALES[index];
            scales[index] = tile(picker, scale + "%", R.drawable.screen, 48, 32, () -> {
                pick(false);
                run("gamescale " + scale, this::games);
            });
        }
    }

    private void pick(boolean open) {
        games.setVisibility(open ? GONE : VISIBLE);
        picker.setVisibility(open ? VISIBLE : GONE);
    }

    private void games() {
        Shell.perf("gamestate", output -> {
            if (!output.matches("[01] [01] [01] \\d+")) return;
            String[] parts = output.split(" ");
            for (int index = 0; index < game.length; index++) {
                boolean active = index < 3 ? parts[index].equals("1") : !parts[3].equals("100");
                game[index].setBackground(Style.glass(getContext(), active));
            }
            caption(game[0], parts[0].equals("1") ? "Bỏ game" : "Thêm game");
            caption(game[3], "Nét " + parts[3] + "% ▾");
            for (int index = 0; index < scales.length; index++)
                scales[index].setBackground(Style.glass(getContext(), SCALES[index].equals(parts[3])));
        });
    }

    private static void caption(ImageView tile, String value) {
        label((TextView) ((LinearLayout) tile.getParent()).getChildAt(1), value);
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
        pick(false);
        highlight();
        games();
        Loop.every(Loop.SECOND, monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        Loop.stop(monitor);
        super.onDetachedFromWindow();
    }
}
