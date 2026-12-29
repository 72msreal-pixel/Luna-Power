package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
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
    private PopupWindow menu;
    private String scale = "100";
    private final Runnable monitor = this::sample;
    private int ticks;

    public StatsPanel(Context context, ModePanel modes, Runnable hide, Runnable exit, int width, Memory memory) {
        super(context, "GPU", "MHz", true, width);
        this.modes = modes;
        button(R.drawable.hide, "Ẩn bảng", hide);
        button(R.drawable.leave, "Tắt bong bóng", exit);
        ram = new LineChart(context, memory);
        LayoutParams chart = new LayoutParams(-1, Style.dp(context, 88));
        chart.bottomMargin = Style.dp(context, 8);
        cards.addView(ram, chart);
        LinearLayout actions = row();
        tile(actions, "Dọn RAM", R.drawable.clean, 56, 36, () -> run("ram", this::sample));
        net[0] = tile(actions, "Tăng mạng", R.drawable.wifi, 56, 36, () -> run("net", this::highlight));

        LinearLayout first = row();
        game[0] = tile(first, "Thêm game", R.drawable.game, 56, 32, () -> run("gameadd", this::games));
        game[1] = tile(first, "Giữ nền", R.drawable.lock, 56, 32, () -> run("gamekeep", this::games));
        LinearLayout second = row();
        game[2] = tile(second, "Dọn khi vào", R.drawable.clean, 56, 32, () -> run("gameclean", this::games));
        game[3] = tile(second, "Nét 100% ▾", R.drawable.screen, 56, 32, this::dropdown);
    }

    private void dropdown() {
        Context context = getContext();
        int width = Style.dp(context, 72), item = Style.dp(context, 32), pad = Style.dp(context, 4);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(VERTICAL);
        list.setPadding(pad, pad, pad, pad);
        GradientDrawable back = new GradientDrawable();
        back.setColor(0xF21B1736);
        back.setCornerRadius(Style.dp(context, 8));
        back.setStroke(Style.dp(context, 1), Style.TEAL);
        list.setBackground(back);

        int height = item * SCALES.length + pad * 2;
        menu = new PopupWindow(list, width, height);
        menu.setOutsideTouchable(true);
        for (String option : SCALES) {
            TextView view = Style.text(context, option + "%", 13, Style.WHITE);
            view.setGravity(Gravity.CENTER);
            if (option.equals(scale)) view.setBackground(Style.glass(context, true));
            Style.pressable(view, () -> {
                menu.dismiss();
                run("gamescale " + option, this::games);
            });
            list.addView(view, new LayoutParams(-1, item));
        }
        View anchor = (View) game[3].getParent();
        menu.showAsDropDown(anchor, (anchor.getWidth() - width) / 2, -anchor.getHeight() - height);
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
            scale = parts[3];
            caption(game[3], "Nét " + scale + "% ▾");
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
        highlight();
        games();
        Loop.every(Loop.SECOND, monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        Loop.stop(monitor);
        if (menu != null) menu.dismiss();
        super.onDetachedFromWindow();
    }
}
