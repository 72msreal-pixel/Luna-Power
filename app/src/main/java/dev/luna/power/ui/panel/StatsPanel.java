package dev.luna.power.ui.panel;

import android.app.ActivityManager;
import android.content.Context;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Gauge;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private final TextView ramText;
    private final LineChart ram;
    private final Gauge cpu;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            sample();
            postDelayed(this, 1000);
        }
    };

    public StatsPanel(Context context, Gauge cpu) {
        super(context, "GPU", "MHz", true);
        this.cpu = cpu;
        ramText = Style.text(context, "RAM --", 12, Style.WHITE);
        cards.addView(ramText);
        ram = new LineChart(context, Style.TEAL, 100);
        cards.addView(ram, new LayoutParams(-1, Style.dp(context, 70)));
        tile(row(), "Dọn RAM", R.drawable.clean, () -> run("ram", this::sample));
    }

    private void sample() {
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
            cpu.show(String.format("%.2f", now / 1e6), now / top);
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
