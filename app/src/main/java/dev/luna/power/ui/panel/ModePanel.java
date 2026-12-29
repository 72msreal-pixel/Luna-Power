package dev.luna.power.ui.panel;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;

public class ModePanel extends Panel {
    private static final String[][] MODES = {
        {"battery", "Tiết kiệm"}, {"balance", "Cân bằng"},
        {"performance", "Hiệu năng"}, {"extreme", "Tối đa"},
    };
    private static final int[] ICONS = {R.drawable.battery, R.drawable.balance, R.drawable.bolt, R.drawable.fire};

    private final ImageView[] tiles = new ImageView[MODES.length];

    final TextView[] status = new TextView[3];

    public ModePanel(Context context, int width) {
        super(context, "CPU", "GHz", false, width);
        header.setPadding(Style.dp(context, 56), 0, 0, 0);
        int[] marks = {R.drawable.clock, R.drawable.cell, R.drawable.temp};
        for (int index = 0; index < marks.length; index++) {
            status[index] = Style.text(context, "", 12, Style.WHITE);
            status[index].setCompoundDrawablesWithIntrinsicBounds(marks[index], 0, 0, 0);
            status[index].setCompoundDrawablePadding(Style.dp(context, 4));
            status[index].setPadding(0, 0, Style.dp(context, 12), 0);
            header.addView(status[index]);
        }
        LinearLayout row = null;
        for (int index = 0; index < MODES.length; index++) {
            if (index % 2 == 0) row = row();
            String mode = MODES[index][0];
            tiles[index] = tile(row, MODES[index][1], ICONS[index], 52, 52, () -> run(mode, this::highlight));
        }
        highlight();
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                tiles[index].setBackground(Style.glass(getContext(), MODES[index][0].equals(current)));
        });
    }
}
