package dev.luna.power.ui.panel;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.ImageView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private final TextView ramText;
    private final LineChart ram;
    private final ModePanel modes;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            sample();
            postDelayed(this, 1000);
        }
    };

    public StatsPanel(Context context, ModePanel modes, Runnable hide, Runnable exit, int width) {
        super(context, "GPU", "MHz", true, width);
        this.modes = modes;
        button(R.drawable.hide, "Ẩn bảng", hide);
        button(R.drawable.leave, "Tắt bong bóng", exit);
        ramText = Style.text(context, "RAM --", 12, Style.WHITE);
        cards.addView(ramText);
        ram = new LineChart(context, Style.TEAL, 100);
        cards.addView(ram, new LayoutParams(-1, Style.dp(context, 70)));
        tile(row(), "Dọn RAM", R.drawable.clean, () -> run("ram", this::sample));
    }

    private void button(int icon, String label, Runnable action) {
        ImageView view = new ImageView(getContext());
        view.setImageResource(icon);
        view.setContentDescription(label);
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(Style.glass(getContext(), false));
        Style.pressable(view, action);
        LayoutParams params = new LayoutParams(Style.dp(getContext(), 40), -1);
        params.leftMargin = Style.dp(getContext(), 8);
        header.addView(view, params);
    }

    private void status() {
        Intent battery = getContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) return;
        modes.status[0].setText(String.format("%tR", System.currentTimeMillis()));
        modes.status[1].setText(battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) + "%");
        modes.status[2].setText(String.format("%.1f°C", battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f));
    }

    private void sample() {
        status();
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        getContext().getSystemService(ActivityManager.class).getMemoryInfo(memory);
        long used = memory.totalMem - memory.availMem;
        ramText.setText(String.format("RAM %.1f / %.1f GB", used / 1e9, memory.totalMem / 1e9));
        ram.push(100f * used / memory.totalMem);
        Shell.perf("stats", output -> {
            if (!output.matches("\\d+ \\d+ \\d+ \\d+")) return;
            String[] parts = output.split(" ");
            float now = Float.parseFloat(parts[0]), top = Float.parseFloat(parts[1]);
            float gpu = Float.parseFloat(parts[2]), limit = Float.parseFloat(parts[3]);
            modes.gauge.show(String.format("%.2f", now / 1e6), now / top);
            gauge.show(gpu > 0 ? String.valueOf(Math.round(gpu / 1e6)) : "--", limit > 0 ? gpu / limit : 0);
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }
}
