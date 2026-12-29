package dev.luna.power.ui.panel;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemClock;
import android.widget.TextView;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private final TextView ramText;
    private final LineChart fps, ram;
    private String app = "";
    private long lastTime;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            sample();
            postDelayed(this, 1000);
        }
    };

    public StatsPanel(Context context) {
        super(context, "FPS", true);
        fps = chart(Style.TEAL, 60);
        ramText = Style.text(context, "RAM --", 12, Style.WHITE);
        add(ramText, -2);
        ram = chart(Style.PURPLE, 100);
    }

    private LineChart chart(int color, float max) {
        LineChart chart = new LineChart(getContext(), color, max);
        add(chart, 70);
        return chart;
    }

    private void sample() {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        getContext().getSystemService(ActivityManager.class).getMemoryInfo(memory);
        long used = memory.totalMem - memory.availMem;
        ramText.setText(String.format("RAM %.1f / %.1f GB", used / 1e9, memory.totalMem / 1e9));
        ram.push(100f * used / memory.totalMem);
        Shell.perf("fps", output -> {
            String[] parts = output.split(" ");
            if (parts.length != 2 || !parts[1].matches("[0-9]+")) return;
            long now = SystemClock.elapsedRealtime();
            if (parts[0].equals(app)) {
                float value = Long.parseLong(parts[1]) * 1000f / (now - lastTime);
                gauge.show(String.valueOf(Math.round(value)));
                fps.push(value);
                caption.setText(app.substring(app.lastIndexOf('.') + 1));
            }
            app = parts[0];
            lastTime = now;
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
        app = "";
        super.onDetachedFromWindow();
    }
}
