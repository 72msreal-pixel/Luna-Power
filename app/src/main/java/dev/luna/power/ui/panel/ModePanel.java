package dev.luna.power.ui.panel;

import android.content.Context;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;

public class ModePanel extends Panel {
    private static final String[][] MODES = {
        {"battery", "TIẾT KIỆM PIN"}, {"balance", "CÂN BẰNG"},
        {"performance", "HIỆU NĂNG"}, {"extreme", "TỐI ĐA (máy nóng)"},
    };

    private final TextView[] tiles = new TextView[MODES.length];

    public ModePanel(Context context, Runnable close) {
        super(context, "LUNA BOOST", Style.HOT);
        for (int index = 0; index < MODES.length; index++) {
            String mode = MODES[index][0];
            tiles[index] = button(MODES[index][1], () -> run(mode));
        }
        button("DỌN RAM", () -> run("ram"));
        button("TẮT BONG BÓNG", close);
        highlight();
    }

    private void run(String command) {
        Shell.perf(command, output -> {
            Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
            highlight();
        });
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                mark(tiles[index], MODES[index][0].equals(current));
        });
    }
}
