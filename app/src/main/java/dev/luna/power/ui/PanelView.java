package dev.luna.power.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.luna.power.R;
import dev.luna.power.core.Shell;

public class PanelView extends LinearLayout {
    private static final String[][] MODES = {
        {"performance", "Hiệu suất"},
        {"balance", "Cân bằng"},
        {"battery", "Tiết kiệm pin"},
        {"extreme", "Tối đa"},
    };
    private static final Pattern CPU = Pattern.compile("đang (\\d+), trần \\d+ / (\\d+)");
    private static final Pattern GPU = Pattern.compile("GPU: trần (\\d+)");

    private final TextView[] buttons = new TextView[MODES.length];
    private final View[] cpuBar = new View[3], ramBar = new View[3];
    private final TextView clock, gpu;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            refresh();
            postDelayed(this, 2000);
        }
    };

    public PanelView(Context context, Runnable onClose) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(12), dp(8), dp(12), dp(12));
        setBackground(Glass.shape(context, 24, Glass.PANEL, Glass.EDGE));

        ImageView close = new ImageView(context);
        close.setImageResource(R.drawable.x);
        close.setContentDescription("Đóng");
        close.setPadding(dp(5), dp(5), dp(5), dp(5));
        close.setOnClickListener(view -> onClose.run());
        LayoutParams corner = new LayoutParams(dp(28), dp(28));
        corner.gravity = Gravity.END;
        addView(close, corner);

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(column("CPU", bar(cpuBar)), weighted());
        clock = text("–", 24);
        header.addView(column("GHz", clock), weighted());
        header.addView(new BubbleView(context), new LayoutParams(dp(52), dp(52)));
        gpu = text("–", 24);
        header.addView(column("GPU MHz", gpu), weighted());
        header.addView(column("RAM", bar(ramBar)), weighted());
        addView(header);

        LinearLayout row = null;
        for (int index = 0; index < MODES.length; index++) {
            if (index % 2 == 0) {
                row = new LinearLayout(context);
                addView(row);
            }
            buttons[index] = button(MODES[index]);
            LayoutParams cell = new LayoutParams(0, dp(44), 1);
            cell.setMargins(dp(4), dp(8), dp(4), 0);
            row.addView(buttons[index], cell);
        }
        highlight();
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

    private void refresh() {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        getContext().getSystemService(ActivityManager.class).getMemoryInfo(memory);
        fill(ramBar, 1 - (float) memory.availMem / memory.totalMem);

        Shell.perf("info", output -> {
            long now = 0, top = 0, fastest = 0;
            for (Matcher match = CPU.matcher(output); match.find(); ) {
                long current = Long.parseLong(match.group(1));
                now += current;
                top += Long.parseLong(match.group(2));
                fastest = Math.max(fastest, current);
            }
            if (top > 0) {
                fill(cpuBar, (float) now / top);
                clock.setText(String.format(Locale.US, "%.1f", fastest / 1000f));
            }
            Matcher match = GPU.matcher(output);
            if (match.find()) gpu.setText(match.group(1));
        });
    }

    private LinearLayout column(String name, View value) {
        LinearLayout column = new LinearLayout(getContext());
        column.setOrientation(VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = text(name, 10);
        title.setAlpha(0.6f);
        column.addView(title);
        column.addView(value);
        return column;
    }

    private LinearLayout bar(View[] blocks) {
        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(VERTICAL);
        for (int index = blocks.length - 1; index >= 0; index--) {
            blocks[index] = new View(getContext());
            LayoutParams size = new LayoutParams(dp(14), dp(9));
            size.topMargin = dp(2);
            bar.addView(blocks[index], size);
        }
        fill(blocks, 0);
        return bar;
    }

    private void fill(View[] blocks, float ratio) {
        int lit = (int) Math.ceil(ratio * blocks.length);
        for (int index = 0; index < blocks.length; index++)
            blocks[index].setBackgroundColor(index < lit ? Glass.ACCENT : Glass.TILE);
    }

    private TextView button(String[] mode) {
        TextView button = text(mode[1], 14);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        paint(button, false);
        button.setOnClickListener(view -> Shell.perf(mode[0], output -> {
            Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
            highlight();
        }));
        return button;
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                paint(buttons[index], MODES[index][0].equals(current));
        });
    }

    private void paint(TextView button, boolean active) {
        button.setBackground(Glass.shape(getContext(), 22,
            active ? 0x805B2DB0 : Glass.TILE, active ? Glass.ACCENT : Glass.EDGE));
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private LayoutParams weighted() {
        return new LayoutParams(0, -2, 1);
    }

    private int dp(int value) {
        return Glass.dp(getContext(), value);
    }
}
