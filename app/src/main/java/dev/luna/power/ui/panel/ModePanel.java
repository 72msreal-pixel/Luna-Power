package dev.luna.power.ui.panel;

import android.content.Context;
import android.widget.LinearLayout;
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

    private final TextView[] tiles = new TextView[MODES.length];

    final TextView status;

    public ModePanel(Context context) {
        super(context, "CPU", "GHz", false);
        status = Style.text(context, "", 13, Style.WHITE);
        header.addView(status);
        LinearLayout row = null;
        for (int index = 0; index < MODES.length; index++) {
            if (index % 2 == 0) row = row();
            String mode = MODES[index][0];
            tiles[index] = tile(row, MODES[index][1], ICONS[index], () -> run(mode, this::highlight));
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
