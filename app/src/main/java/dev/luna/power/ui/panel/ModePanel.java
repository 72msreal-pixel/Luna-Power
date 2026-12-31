package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import dev.luna.power.ui.overlay.HellDialog;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.HeatTint;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Tabs;

public class ModePanel extends Panel {
    private static final String[] MODES = {"battery", "balance", "performance", "extreme"};
    private static final String[] LABELS = {"Tiết kiệm", "Cân bằng", "Hiệu năng", "Tối đa"};
    private static final int[] ICONS = {R.drawable.battery, R.drawable.balance, R.drawable.bolt, R.drawable.fire};

    private static final String[] TABS = {"Chế độ", "Nhiệt độ"};
    private static int tab;

    private final ImageView[] tiles = new ImageView[MODES.length];

    private final ImageView hell;
    public HeatTint tint;
    final TextView[] status = new TextView[3];

    public ModePanel(Context context, int width) {
        super(context, "CPU", "GHz", false, width);
        header.setPadding(0, 0, 0, 0);
        int[] marks = {R.drawable.clock, R.drawable.cell, R.drawable.temp};
        for (int index = 0; index < marks.length; index++) {
            status[index] = Style.text(context, "", 12, Style.WHITE);
            status[index].setCompoundDrawablesWithIntrinsicBounds(marks[index], 0, 0, 0);
            status[index].setCompoundDrawablePadding(Style.dp(context, 4));
            status[index].setPadding(0, 0, Style.dp(context, 12), 0);
            header.addView(status[index]);
        }
        LinearLayout modes = Style.column(context);
        cards.addView(new Tabs(context, TABS, tab, page -> tab = page, modes, new TempPage(context)), -1, -2);
        LinearLayout row = null;
        for (int index = 0; index < MODES.length; index++) {
            if (index % 2 == 0) row = row(modes);
            String mode = MODES[index];
            tiles[index] = tile(row, LABELS[index], ICONS[index], 52, 52, () -> run(mode, this::highlight));
        }
        row = row(modes);
        hell = tile(row, "Địa ngục", R.drawable.skull, 52, 52,
                () -> HellDialog.show(getContext(), () -> run("hell", this::highlight)));
        row.addView(new android.view.View(context), new LayoutParams(0, 1, 1));
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) highlight();
    }

    private void highlight() {
        Shell.perf("current", mode -> {
            android.graphics.drawable.GradientDrawable back = Style.glass(getContext(), "hell".equals(mode));
            if ("hell".equals(mode)) back.setColors(HellDialog.HOT);
            hell.setBackground(back);
            tint.to("hell".equals(mode));
            for (int index = 0; index < MODES.length; index++)
                tiles[index].setBackground(Style.glass(getContext(), MODES[index].equals(mode)));
        });
    }
}
