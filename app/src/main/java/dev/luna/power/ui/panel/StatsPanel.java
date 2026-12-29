package dev.luna.power.ui.panel;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemClock;
import android.widget.TextView;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.LineChart;

public class StatsPanel extends Panel {
    private final TextView fpsText, ramText, info;
    private final LineChart fps, ram;
    private long lastFlips = -1, lastTime;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            sample();
            postDelayed(this, 1000);
        }
    };

    public StatsPanel(Context context) {
        super(context, "MONITOR", Style.ACCENT);
        fpsText = text("FPS --", 20, Style.ACCENT);
        fps = chart(Style.ACCENT, 60);
        ramText = text("RAM --", 14, Style.HOT);
        ram = chart(Style.HOT, 100);
        info = text("", 10, 0xB3FFFFFF);
    }

    private LineChart chart(int color, float max) {
        LineChart chart = new LineChart(getContext(), color, max);
        addView(chart, new LayoutParams(-1, Style.dp(getContext(), 70)));
        return chart;
    }

    private void sample() {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        getContext().getSystemService(ActivityManager.class).getMemoryInfo(memory);
        long used = memory.totalMem - memory.availMem;
        ramText.setText(String.format("RAM %.1f / %.1f GB", used / 1e9, memory.totalMem / 1e9));
        ram.push(100f * used / memory.totalMem);
        Shell.perf("flips", output -> {
            if (!output.matches("[0-9a-f]+")) return;
            long count = Long.parseLong(output, 16), now = SystemClock.elapsedRealtime();
            if (lastFlips >= 0 && now > lastTime) {
                float value = (count - lastFlips) * 1000f / (now - lastTime);
                fpsText.setText("FPS " + Math.round(value));
                fps.push(value);
            }
            lastFlips = count;
            lastTime = now;
        });
        Shell.perf("info", output -> info.setText(output.replace(";", "\n").trim()));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        lastFlips = -1;
        super.onDetachedFromWindow();
    }
}
