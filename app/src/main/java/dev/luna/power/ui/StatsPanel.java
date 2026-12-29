package dev.luna.power.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.R;
import dev.luna.power.core.FpsMeter;
import dev.luna.power.core.Shell;

public class StatsPanel extends Card {
    private final FpsMeter meter = new FpsMeter();
    private final LineChart chart;
    private final TextView fps, ram;
    private final ProgressBar bar;
    private final Runnable monitor = this::refresh;

    public StatsPanel(Context context) {
        super(context);
        header(R.drawable.zap, "Giám sát");

        LinearLayout speed = item(VERTICAL);
        fps = label("-- FPS", 18);
        speed.addView(fps, new LayoutParams(-1, -2));
        chart = new LineChart(context);
        speed.addView(chart, new LayoutParams(-1, dp(64)));

        LinearLayout memory = item(VERTICAL);
        ram = label("RAM", 12);
        memory.addView(ram, new LayoutParams(-1, -2));
        bar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(ColorStateList.valueOf(Glass.ACCENT));
        memory.addView(bar, new LayoutParams(-1, dp(14)));

        TextView clean = label("Dọn RAM", 13);
        clean.setGravity(Gravity.CENTER);
        clean.setTextColor(0xFF111214);
        clean.setPadding(0, dp(9), 0, dp(9));
        clean.setBackground(Glass.shape(context, 14, Glass.ACCENT));
        clean.setOnClickListener(view -> Shell.perf("ram",
            output -> Toast.makeText(context, output, Toast.LENGTH_SHORT).show()));
        addView(clean, new LayoutParams(-1, -2));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }

    private void refresh() {
        meter.sample(value -> {
            fps.setText(value + " FPS");
            chart.add(value);
        });

        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        getContext().getSystemService(ActivityManager.class).getMemoryInfo(memory);
        long used = memory.totalMem - memory.availMem;
        ram.setText(String.format("RAM %.1f / %.1f GB", used / 1e9, memory.totalMem / 1e9));
        bar.setProgress((int) (used * 100 / memory.totalMem));

        postDelayed(monitor, 1000);
    }
}
